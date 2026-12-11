pipeline {
    agent any

    environment {
        AWS_REGION     = 'ap-southeast-2'
        ECR_REPO       = 'eventease-backend'
        IMAGE_TAG      = "${env.BUILD_NUMBER}"
        CONTAINER_NAME = 'eventease-backend'
        DOCKER_NETWORK = 'eventease-net'
    }

    stages {
        stage('1. Checkout GitHub') {
            steps {
                checkout scm
            }
        }

        stage('2. Maven Test & Build') {
            steps {
                sh 'mvn clean test package -B'
            }
        }

        stage('3. SonarQube Scan') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:4.0.0.4121:sonar -Dsonar.projectKey=eventease-backend -Dsonar.projectName="EventEase Backend" -Dsonar.host.url="${SONAR_HOST_URL}" -Dsonar.login="${SONAR_AUTH_TOKEN}"'
                }
            }
        }

        stage('4. SonarQube Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('5. Docker Build') {
            steps {
                script {
                    env.ECR_REGISTRY = "${env.AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com"
                }
                sh """
                    docker build \
                      -t ${env.ECR_REGISTRY}/${ECR_REPO}:${IMAGE_TAG} \
                      -t ${env.ECR_REGISTRY}/${ECR_REPO}:latest .
                """
            }
        }

        stage('6. Push to AWS ECR') {
            steps {
                sh """
                    aws ecr get-login-password --region ${AWS_REGION} | docker login --username AWS --password-stdin ${env.ECR_REGISTRY}
                    docker push ${env.ECR_REGISTRY}/${ECR_REPO}:${IMAGE_TAG}
                    docker push ${env.ECR_REGISTRY}/${ECR_REPO}:latest
                """
            }
        }

        stage('7. Deploy to EC2') {
            steps {
                sshagent(['ec2-ssh-key']) {
                    sh """
                        ssh -o StrictHostKeyChecking=no ec2-user@${env.EC2_HOST} '
                          aws ecr get-login-password --region ${AWS_REGION} | docker login --username AWS --password-stdin ${env.ECR_REGISTRY}
                          docker network create ${DOCKER_NETWORK} || true
                          docker pull ${env.ECR_REGISTRY}/${ECR_REPO}:${IMAGE_TAG}
                          docker rm -f ${CONTAINER_NAME} || true
                          docker run -d --name ${CONTAINER_NAME} --restart unless-stopped --network ${DOCKER_NETWORK} -p 8080:8080 --env-file /opt/eventease/.env ${env.ECR_REGISTRY}/${ECR_REPO}:${IMAGE_TAG}
                          docker image prune -f
                        '
                    """
                }
            }
        }
    }

    post {
        always {
            sh 'docker rmi ${ECR_REGISTRY}/${ECR_REPO}:${IMAGE_TAG} || true'
        }
    }
}
