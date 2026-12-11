package com.sece.eventease.config;

import com.sece.eventease.entity.*;
import com.sece.eventease.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final VenueRepository venueRepository;
    private final MainEventRepository mainEventRepository;
    private final SubEventRepository subEventRepository;
    private final VenueRequestRepository venueRequestRepository;
    private final MainRegistrationRepository mainRegistrationRepository;
    private final SubRegistrationRepository subRegistrationRepository;
    private final EntryLogRepository entryLogRepository;
    private final FoodLogRepository foodLogRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("EventEase MySQL database already initialized.");
            return;
        }

        log.info("Seeding EventEase 2.0 initial Sri Eshwar College of Engineering dataset into MySQL...");
        String defaultHash = passwordEncoder.encode("password123");

        seedUsers(defaultHash);
        seedVenues();
        seedMainEvents();
        seedSubEvents();
        seedVenueRequests();
        seedMainRegistrations();
        seedSubRegistrations();
        seedLogsAndNotifications();

        log.info("EventEase 2.0 MySQL seeding complete!");
    }

    private void seedUsers(String passwordHash) {
        userRepository.saveAll(List.of(
                User.builder()
                        .id("usr_superadmin")
                        .name("Dr. K. Sudhakar")
                        .email("admin@sece.ac.in")
                        .password(passwordHash)
                        .role("super_admin")
                        .designation("Principal & Chief Event Organiser")
                        .department("Administration")
                        .phone("+91 94432 10001")
                        .avatar("https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=250")
                        .status("approved")
                        .build(),
                User.builder()
                        .id("usr_mgr_ramesh")
                        .name("Prof. Ramesh Kumar")
                        .email("ramesh.cse@sece.ac.in")
                        .password(passwordHash)
                        .role("event_manager")
                        .designation("Associate Professor & Fine Arts Convenor")
                        .department("Computer Science & Engineering")
                        .phone("+91 98421 22301")
                        .avatar("https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=250")
                        .status("approved")
                        .assignedMainEventIds(List.of("me_inferno_2027"))
                        .experience("8 years managing collegiate cultural festivals")
                        .registeredAt("2026-10-12")
                        .build(),
                User.builder()
                        .id("usr_mgr_kavitha")
                        .name("Dr. Kavitha S.")
                        .email("kavitha.ece@sece.ac.in")
                        .password(passwordHash)
                        .role("event_manager")
                        .designation("Professor & Techfest Advisor")
                        .department("Electronics & Communication")
                        .phone("+91 98421 33402")
                        .avatar("https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&q=80&w=250")
                        .status("approved")
                        .assignedMainEventIds(List.of("me_inferno_2027", "me_techfest_2027"))
                        .experience("12 years organizing national symposiums & hackathons")
                        .registeredAt("2026-10-15")
                        .build(),
                User.builder()
                        .id("usr_mgr_vignesh")
                        .name("Prof. Vigneshwaran R.")
                        .email("vignesh.mech@sece.ac.in")
                        .password(passwordHash)
                        .role("event_manager")
                        .designation("Assistant Professor")
                        .department("Mechanical Engineering")
                        .phone("+91 98421 44503")
                        .avatar("https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&q=80&w=250")
                        .status("pending_approval")
                        .assignedMainEventIds(List.of())
                        .experience("4 years coordinating SAE sports and auto club")
                        .registeredAt("2026-11-25")
                        .build(),
                User.builder()
                        .id("usr_std_rahul")
                        .name("Rahul Sharma")
                        .email("rahul.23cs@sece.ac.in")
                        .password(passwordHash)
                        .registerNumber("711523104088")
                        .role("student")
                        .department("Computer Science & Engineering")
                        .year("3rd Year")
                        .phone("+91 98765 43210")
                        .avatar("https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&q=80&w=250")
                        .status("approved")
                        .build(),
                User.builder()
                        .id("usr_std_ananya")
                        .name("Ananya Deshmukh")
                        .email("ananya.23it@sece.ac.in")
                        .password(passwordHash)
                        .registerNumber("711523205012")
                        .role("student")
                        .department("Information Technology")
                        .year("3rd Year")
                        .phone("+91 98765 11223")
                        .avatar("https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=250")
                        .status("approved")
                        .build(),
                User.builder()
                        .id("usr_std_siddharth")
                        .name("Siddharth Menon")
                        .email("siddharth.22ec@sece.ac.in")
                        .password(passwordHash)
                        .registerNumber("711522106045")
                        .role("student")
                        .department("Electronics & Communication")
                        .year("4th Year")
                        .phone("+91 98765 33445")
                        .avatar("https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?auto=format&fit=crop&q=80&w=250")
                        .status("approved")
                        .build(),
                User.builder()
                        .id("usr_reg_staff")
                        .name("Karthik Narayanan")
                        .email("regstaff1@sece.ac.in")
                        .password(passwordHash)
                        .staffId("SECE-STF-REG01")
                        .role("registration_staff")
                        .assignedGate("Main Gate Counter 1")
                        .phone("+91 97500 11200")
                        .avatar("https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?auto=format&fit=crop&q=80&w=250")
                        .status("active")
                        .build(),
                User.builder()
                        .id("usr_food_staff")
                        .name("Murugan S.")
                        .email("foodstaff1@sece.ac.in")
                        .password(passwordHash)
                        .staffId("SECE-STF-FOOD01")
                        .role("food_staff")
                        .assignedStation("College Food Court Block A")
                        .phone("+91 97500 22300")
                        .avatar("https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&q=80&w=250")
                        .status("active")
                        .build()
        ));
    }

    private void seedVenues() {
        venueRepository.saveAll(List.of(
                Venue.builder().id("ven_auditorium").name("Main Auditorium").type("Auditorium")
                        .building("Central Academic Complex").floor("Ground Floor").capacity(1200)
                        .facilities(List.of("Dolby Digital 7.1 Sound", "Dual 4K Laser Projection", "Full AC", "Motorized Stage Lighting", "Green Rooms (Boys & Girls)", "Podium & 10 Wireless Mics"))
                        .description("Premier air-conditioned performance theater with tiered continental seating, backstage dressing rooms, and digital broadcast suites.")
                        .image("https://images.unsplash.com/photo-1517457373958-b7bdd4587205?auto=format&fit=crop&q=80&w=800")
                        .status("available").build(),
                Venue.builder().id("ven_oat").name("Open Air Theatre (OAT)").type("Open Air Theatre")
                        .building("Campus Quadrangle Plaza").floor("Ground Level").capacity(2500)
                        .facilities(List.of("Concert Line-Array Speakers", "Massive LED Video Wall", "Flood Lighting Rig", "Open Stage Platform", "Power Generator 250kVA"))
                        .description("Open amphitheatre for large collegiate rock concerts, mega DJ nights, battle of bands, and inaugural flag-off.")
                        .image("https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&q=80&w=800")
                        .status("available").build(),
                Venue.builder().id("ven_hall_a").name("Sir C.V. Raman Seminar Hall A").type("Seminar Hall")
                        .building("Science & Humanities Block").floor("1st Floor").capacity(300)
                        .facilities(List.of("Acoustic Paneling", "Dual HD Displays", "Collar Mics", "Centralized AC", "Presenter Smart Screen"))
                        .description("Acoustically treated auditorium ideal for keynote paper presentations, technical symposiums, and short film screenings.")
                        .image("https://images.unsplash.com/photo-1587825140708-dfaf72ae4b04?auto=format&fit=crop&q=80&w=800")
                        .status("available").build(),
                Venue.builder().id("ven_hall_b").name("Dr. Vikram Sarabhai Seminar Hall B").type("Seminar Hall")
                        .building("Mechanical & Civil Block").floor("2nd Floor").capacity(250)
                        .facilities(List.of("Smart Podium", "Surround Audio", "Interactive Whiteboard", "Video Conferencing Bridge", "AC"))
                        .description("Medium seminar hall with tiered seating, multi-angle camera recording, and conference podium.")
                        .image("https://images.unsplash.com/photo-1497366216548-37526070297c?auto=format&fit=crop&q=80&w=800")
                        .status("available").build(),
                Venue.builder().id("ven_conference").name("Executive Board Conference Room").type("Conference Hall")
                        .building("Administrative Block").floor("3rd Floor").capacity(80)
                        .facilities(List.of("Round Boardroom Table", "PTZ Auto-track Cameras", "Ceiling Microphone Array", "Dual 85-inch UHD Displays"))
                        .description("Executive meeting hall for judges, college advisory reviews, guest dignitaries, and prize committee deliberations.")
                        .image("https://images.unsplash.com/photo-1517502884422-41eaead166d4?auto=format&fit=crop&q=80&w=800")
                        .status("available").build(),
                Venue.builder().id("ven_lab_ai").name("Central AI & Computing Laboratory").type("Computer Laboratory")
                        .building("Turing Technology Tower").floor("4th Floor").capacity(150)
                        .facilities(List.of("150 High-End Workstations", "Dual Gigabit Fiber Internet", "Overhead Projector Screens", "100% UPS Backup"))
                        .description("High-performance computing laboratory for 24-hour coding hackathons, technical quizzes, and CTF challenges.")
                        .image("https://images.unsplash.com/photo-1562774053-701939374585?auto=format&fit=crop&q=80&w=800")
                        .status("available").build(),
                Venue.builder().id("ven_indoor_stadium").name("Sri Eshwar Indoor Sports Complex").type("Indoor Stadium")
                        .building("Sports Complex").floor("Ground Level").capacity(600)
                        .facilities(List.of("Maple Wood Badminton Courts", "Scoreboards", "PA System", "Spectator Bleachers", "Changing Rooms"))
                        .description("Multi-purpose indoor stadium for table tennis, badminton, chess, martial arts demos, and indoor cultural contests.")
                        .image("https://images.unsplash.com/photo-1534438327276-14e5300c3a48?auto=format&fit=crop&q=80&w=800")
                        .status("available").build(),
                Venue.builder().id("ven_court_bb").name("Floodlit Basketball Arena").type("Sports Arena")
                        .building("Outdoor Sports Pavilion").floor("Ground Level").capacity(400)
                        .facilities(List.of("FIBA Regulation Court", "High-Mast LED Floodlights", "Electronic Timer & Scoreboard", "Bleacher Seating"))
                        .description("Outdoor championship basketball court for 3x3 showdowns, street dance battles, and open games.")
                        .image("https://images.unsplash.com/photo-1546519638-68e109498ffc?auto=format&fit=crop&q=80&w=800")
                        .status("available").build(),
                Venue.builder().id("ven_drawing_hall").name("Mechanical Drawing & Exhibition Studio").type("Exhibition Hall")
                        .building("Mechanical Wing").floor("1st Floor").capacity(120)
                        .facilities(List.of("Natural Skylight Illumination", "Adjustable Display Boards", "High-Ceiling Ventilation", "Spotlighting"))
                        .description("Spacious creative studio for photography exhibits, poster presentations, short film poster showcases, and art galleries.")
                        .image("https://images.unsplash.com/photo-1509062522246-3755977927d7?auto=format&fit=crop&q=80&w=800")
                        .status("available").build(),
                Venue.builder().id("ven_smart_c201").name("Smart Interactive Classroom Block C-201").type("Classroom Block")
                        .building("Block C - ECE Block").floor("2nd Floor").capacity(90)
                        .facilities(List.of("Smart Touch Interactive Board", "Modular Mobile Desks", "AC", "Collar Mic"))
                        .description("Flexible interactive classroom suited for workshops, club team briefings, and prelim rounds of quiz contests.")
                        .image("https://images.unsplash.com/photo-1580582932707-520aed937b7b?auto=format&fit=crop&q=80&w=800")
                        .status("available").build()
        ));
    }

    private void seedMainEvents() {
        mainEventRepository.saveAll(List.of(
                MainEvent.builder()
                        .id("me_inferno_2027")
                        .name("INFERNO 2027 – Annual College Culturals")
                        .category("Cultural Festival")
                        .description("Sri Eshwar College of Engineering proudly presents INFERNO 2027: South India’s premier inter-collegiate cultural fiesta!")
                        .banner("https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&q=80&w=1200")
                        .startDate("2027-02-18").endDate("2027-02-20")
                        .registrationStartDate("2027-01-01").registrationDeadline("2027-02-15")
                        .location("Sri Eshwar College of Engineering Campus, Kinathukadavu")
                        .contactEmail("inferno2027@sece.ac.in").contactPhone("+91 94432 10001")
                        .capacity(2500).registeredCount(1420)
                        .rules("Valid College Student ID Card is mandatory for entry. Free hot lunch box provided with Main Event QR pass.")
                        .status("published")
                        .assignedManagerIds(List.of("usr_mgr_ramesh", "usr_mgr_kavitha"))
                        .foodDistributionEligible(true).createdAt("2026-11-01").build(),
                MainEvent.builder()
                        .id("me_techfest_2027")
                        .name("ESWARA TECHFEST 2027 – National Symposium")
                        .category("Technical Festival")
                        .description("The flagship national technical symposium uniting 1500+ aspiring tech leaders for 24-hour AI & Web3 hackathons.")
                        .banner("https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&q=80&w=1200")
                        .startDate("2027-03-12").endDate("2027-03-13")
                        .registrationStartDate("2027-02-01").registrationDeadline("2027-03-08")
                        .location("Central Academic Block & Tech Tower Labs")
                        .contactEmail("techfest2027@sece.ac.in").contactPhone("+91 98421 33402")
                        .capacity(1500).registeredCount(880)
                        .rules("Laptops with chargers required for coding tracks.")
                        .status("published")
                        .assignedManagerIds(List.of("usr_mgr_kavitha"))
                        .foodDistributionEligible(true).createdAt("2026-11-10").build()
        ));
    }

    private void seedSubEvents() {
        subEventRepository.saveAll(List.of(
                SubEvent.builder().id("se_dance_27").parentMainEventId("me_inferno_2027")
                        .parentMainEventName("INFERNO 2027 – Annual College Culturals")
                        .name("Step Up – Inter-College Choreonite Dance Battle").category("Dance Competition")
                        .description("Showcase your collegiate squad’s rhythm and sync in classical fusion, hip-hop, and Bollywood thematic group choreography.")
                        .banner("https://images.unsplash.com/photo-1508700115892-45ecd05ae2ad?auto=format&fit=crop&q=80&w=800")
                        .eventDate("2027-02-18").startTime("10:00").endTime("13:30")
                        .venueId("ven_auditorium").venueName("Main Auditorium").venueStatus("venue_approved")
                        .assignedManagerId("usr_mgr_ramesh").assignedManagerName("Prof. Ramesh Kumar")
                        .participationType("team").teamSize("6 to 18 Members").maxParticipants(180).registeredCount(144)
                        .rules("Time limit 6+2 mins. Props permitted with prior clearance.")
                        .registrationDeadline("2027-02-14").status("published").attendanceSessionCode("ATT-DANCE-2027").build(),
                SubEvent.builder().id("se_bands_27").parentMainEventId("me_inferno_2027")
                        .parentMainEventName("INFERNO 2027 – Annual College Culturals")
                        .name("Decibel Clash – Battle of the Rock & Fusion Bands").category("Battle of Bands")
                        .description("Epic collegiate rock battle featuring original compositions and cover songs.")
                        .banner("https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&q=80&w=800")
                        .eventDate("2027-02-19").startTime("17:00").endTime("21:30")
                        .venueId("ven_oat").venueName("Open Air Theatre (OAT)").venueStatus("venue_approved")
                        .assignedManagerId("usr_mgr_ramesh").assignedManagerName("Prof. Ramesh Kumar")
                        .participationType("team").teamSize("3 to 8 Members").maxParticipants(80).registeredCount(65)
                        .rules("Standard 5-piece drum kit provided on stage.")
                        .registrationDeadline("2027-02-15").status("published").attendanceSessionCode("ATT-BAND-2027").build(),
                SubEvent.builder().id("se_singing_27").parentMainEventId("me_inferno_2027")
                        .parentMainEventName("INFERNO 2027 – Annual College Culturals")
                        .name("Voice of SECE – Solo Acoustic & Carnatic Singing").category("Singing Competition")
                        .description("Solo vocal competition divided into Carnatic/Hindustani classical, semi-classical, and western acoustic categories.")
                        .banner("https://images.unsplash.com/photo-1516450360452-9312f5e86fc7?auto=format&fit=crop&q=80&w=800")
                        .eventDate("2027-02-18").startTime("14:00").endTime("17:30")
                        .venueId("ven_hall_a").venueName("Sir C.V. Raman Seminar Hall A").venueStatus("venue_approved")
                        .assignedManagerId("usr_mgr_ramesh").assignedManagerName("Prof. Ramesh Kumar")
                        .participationType("individual").teamSize("1 Member").maxParticipants(50).registeredCount(42)
                        .rules("Shruti box and acoustic guitar accompaniment permitted.")
                        .registrationDeadline("2027-02-14").status("published").attendanceSessionCode("ATT-SING-2027").build(),
                SubEvent.builder().id("se_fashion_27").parentMainEventId("me_inferno_2027")
                        .parentMainEventName("INFERNO 2027 – Annual College Culturals")
                        .name("Vogue Panorama – Ethnic Fusion Fashion Runway").category("Fashion Show")
                        .description("Glamour, sustainability, and Indian textile pride on the ramp.")
                        .banner("https://images.unsplash.com/photo-1509631179647-0177331693ae?auto=format&fit=crop&q=80&w=800")
                        .eventDate("2027-02-19").startTime("14:00").endTime("17:00")
                        .venueId("ven_auditorium").venueName("Main Auditorium").venueStatus("venue_approved")
                        .assignedManagerId("usr_mgr_ramesh").assignedManagerName("Prof. Ramesh Kumar")
                        .participationType("team").teamSize("8 to 14 Models").maxParticipants(120).registeredCount(95)
                        .rules("Theme: Cyberpunk Khadi & Indian Heritage.")
                        .registrationDeadline("2027-02-15").status("published").attendanceSessionCode("ATT-FASHION-2027").build(),
                SubEvent.builder().id("se_photo_27").parentMainEventId("me_inferno_2027")
                        .parentMainEventName("INFERNO 2027 – Annual College Culturals")
                        .name("Aperture Lens – Live Campus Photography Contest").category("Photography")
                        .description("Live photo-walk capturing the spirit across the vibrant Sri Eshwar campus.")
                        .banner("https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format&fit=crop&q=80&w=800")
                        .eventDate("2027-02-19").startTime("09:30").endTime("13:00")
                        .venueId("ven_drawing_hall").venueName("Mechanical Drawing & Exhibition Studio").venueStatus("venue_approved")
                        .assignedManagerId("usr_mgr_kavitha").assignedManagerName("Dr. Kavitha S.")
                        .participationType("individual").teamSize("1 Member").maxParticipants(75).registeredCount(58)
                        .rules("DSLR/Mirrorless cameras only.")
                        .registrationDeadline("2027-02-15").status("published").attendanceSessionCode("ATT-PHOTO-2027").build(),
                SubEvent.builder().id("se_shortfilm_27").parentMainEventId("me_inferno_2027")
                        .parentMainEventName("INFERNO 2027 – Annual College Culturals")
                        .name("CineScope – Student Short Film Premiere").category("Short Film")
                        .description("Screening and critical evaluation of original fictional and documentary collegiate short films.")
                        .banner("https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&q=80&w=800")
                        .eventDate("2027-02-20").startTime("10:00").endTime("14:00")
                        .venueId("ven_hall_b").venueName("Dr. Vikram Sarabhai Seminar Hall B").venueStatus("venue_approved")
                        .assignedManagerId("usr_mgr_kavitha").assignedManagerName("Dr. Kavitha S.")
                        .participationType("team").teamSize("Crew up to 5").maxParticipants(60).registeredCount(45)
                        .rules("Run time 7 to 15 minutes. 1080p MP4 format.")
                        .registrationDeadline("2027-02-16").status("published").attendanceSessionCode("ATT-FILM-2027").build(),
                SubEvent.builder().id("se_quiz_27").parentMainEventId("me_inferno_2027")
                        .parentMainEventName("INFERNO 2027 – Annual College Culturals")
                        .name("BrainWreck – General & Pop Culture Grand Quiz").category("Technical Quiz")
                        .description("Fast-paced quiz on cinema, pop culture, tech breakthroughs, history, and meme lore.")
                        .banner("https://images.unsplash.com/photo-1606326608606-aa0b62935f2b?auto=format&fit=crop&q=80&w=800")
                        .eventDate("2027-02-20").startTime("13:00").endTime("16:30")
                        .venueId("ven_hall_a").venueName("Sir C.V. Raman Seminar Hall A").venueStatus("venue_approved")
                        .assignedManagerId("usr_mgr_kavitha").assignedManagerName("Dr. Kavitha S.")
                        .participationType("team").teamSize("2 to 3 Members").maxParticipants(90).registeredCount(72)
                        .rules("Written prelims round followed by top 6 teams on-stage buzzer finals.")
                        .registrationDeadline("2027-02-16").status("published").attendanceSessionCode("ATT-QUIZ-2027").build(),
                SubEvent.builder().id("se_treasure_27").parentMainEventId("me_inferno_2027")
                        .parentMainEventName("INFERNO 2027 – Annual College Culturals")
                        .name("Inferno Cryptic Quest – Campus Treasure Hunt").category("Treasure Hunt")
                        .description("Solve riddles and race across Sri Eshwar buildings to unearth the legendary Inferno artifact.")
                        .banner("https://images.unsplash.com/photo-1518709268805-4e9042af9f23?auto=format&fit=crop&q=80&w=800")
                        .eventDate("2027-02-20").startTime("09:00").endTime("13:00")
                        .venueId("ven_court_bb").venueName("Floodlit Basketball Arena").venueStatus("venue_approved")
                        .assignedManagerId("usr_mgr_ramesh").assignedManagerName("Prof. Ramesh Kumar")
                        .participationType("team").teamSize("4 Members").maxParticipants(120).registeredCount(110)
                        .rules("Fair play rules apply.")
                        .registrationDeadline("2027-02-16").status("published").attendanceSessionCode("ATT-HUNT-2027").build(),
                SubEvent.builder().id("se_hackathon_27").parentMainEventId("me_techfest_2027")
                        .parentMainEventName("ESWARA TECHFEST 2027 – National Symposium")
                        .name("HackSprint 2027 – 24-Hour AI & Web3 Hackathon").category("Hackathon")
                        .description("24-hour sprint in Turing AI lab designing generative AI workflows and decentralized infrastructure.")
                        .banner("https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&q=80&w=800")
                        .eventDate("2027-03-12").startTime("09:00").endTime("21:00")
                        .venueId("ven_lab_ai").venueName("Central AI & Computing Laboratory").venueStatus("venue_approved")
                        .assignedManagerId("usr_mgr_kavitha").assignedManagerName("Dr. Kavitha S.")
                        .participationType("team").teamSize("2 to 4 Members").maxParticipants(120).registeredCount(88)
                        .rules("Open-source APIs permitted.")
                        .registrationDeadline("2027-03-09").status("published").attendanceSessionCode("ATT-HACK-2027").build()
        ));
    }

    private void seedVenueRequests() {
        venueRequestRepository.saveAll(List.of(
                VenueRequest.builder().id("vr_01").subEventId("se_dance_27")
                        .subEventName("Step Up – Inter-College Choreonite Dance Battle").mainEventId("me_inferno_2027")
                        .venueId("ven_auditorium").venueName("Main Auditorium")
                        .managerId("usr_mgr_ramesh").managerName("Prof. Ramesh Kumar")
                        .requesterId("usr_mgr_ramesh").requesterName("Prof. Ramesh Kumar")
                        .date("2027-02-18").startTime("10:00").endTime("13:30").expectedParticipants(180)
                        .purpose("Auditorium stage lighting, green room access, and sound checks for dance finals.")
                        .requirements("Stage sound system, 4 lapel microphones, AC on full blast, 2 green rooms.")
                        .status("approved").approvedBy("Dr. K. Sudhakar (Super Admin)").approvalDate("2026-11-15")
                        .createdAt("2026-11-14").build(),
                VenueRequest.builder().id("vr_02").subEventId("se_bands_27")
                        .subEventName("Decibel Clash – Battle of the Rock & Fusion Bands").mainEventId("me_inferno_2027")
                        .venueId("ven_oat").venueName("Open Air Theatre (OAT)")
                        .managerId("usr_mgr_ramesh").managerName("Prof. Ramesh Kumar")
                        .requesterId("usr_mgr_ramesh").requesterName("Prof. Ramesh Kumar")
                        .date("2027-02-19").startTime("17:00").endTime("21:30").expectedParticipants(1500)
                        .purpose("Open-air high wattage rock concert live performance stage.")
                        .requirements("Line-array speakers, drum riser, LED backdrop wall, generator backup.")
                        .status("approved").approvedBy("Dr. K. Sudhakar (Super Admin)").approvalDate("2026-11-16")
                        .createdAt("2026-11-15").build(),
                VenueRequest.builder().id("vr_03").subEventId("se_treasure_27")
                        .subEventName("Inferno Cryptic Quest – Campus Treasure Hunt").mainEventId("me_inferno_2027")
                        .venueId("ven_hall_a").venueName("Sir C.V. Raman Seminar Hall A")
                        .managerId("usr_mgr_ramesh").managerName("Prof. Ramesh Kumar")
                        .requesterId("usr_mgr_ramesh").requesterName("Prof. Ramesh Kumar")
                        .date("2027-02-20").startTime("09:00").endTime("13:00").expectedParticipants(150)
                        .purpose("Team briefing, riddle clue dispensing, and safe return zone.")
                        .requirements("Projector display for leaderboard timer.")
                        .status("rejected").approvedBy("Dr. K. Sudhakar (Super Admin)").approvalDate("2026-11-18")
                        .rejectionReason("Seminar Hall A is reserved for the BrainWreck Grand Quiz on the same morning. Please re-apply for Basketball Court or Drawing Hall.")
                        .createdAt("2026-11-17").build(),
                VenueRequest.builder().id("vr_04").subEventId("se_treasure_27")
                        .subEventName("Inferno Cryptic Quest – Campus Treasure Hunt").mainEventId("me_inferno_2027")
                        .venueId("ven_court_bb").venueName("Floodlit Basketball Arena")
                        .managerId("usr_mgr_ramesh").managerName("Prof. Ramesh Kumar")
                        .requesterId("usr_mgr_ramesh").requesterName("Prof. Ramesh Kumar")
                        .date("2027-02-20").startTime("09:00").endTime("13:00").expectedParticipants(150)
                        .purpose("Re-application after rejection: Outdoor registration desk and starting point for campus treasure hunt.")
                        .requirements("Canopy tents, folding tables, public address megaphone.")
                        .status("approved").approvedBy("Dr. K. Sudhakar (Super Admin)").approvalDate("2026-11-19")
                        .createdAt("2026-11-18").build()
        ));
    }

    private void seedMainRegistrations() {
        mainRegistrationRepository.saveAll(List.of(
                MainRegistration.builder().id("mreg_101").mainEventId("me_inferno_2027")
                        .mainEventName("INFERNO 2027 – Annual College Culturals")
                        .studentId("usr_std_rahul").studentName("Rahul Sharma").registerNumber("711523104088")
                        .department("Computer Science & Engineering").year("3rd Year").email("rahul.23cs@sece.ac.in")
                        .phone("+91 98765 43210").entryTicketId("ME-ENTRY-INF27-9481")
                        .registrationStatus("confirmed").entryStatus("entered").entryTimestamp("2027-02-18 09:12 AM")
                        .entryStaffName("Karthik Narayanan").foodStatus("collected").foodCollectedAt("2027-02-18 01:25 PM")
                        .foodStaffName("Murugan S.").registrationDate("2027-01-15").build(),
                MainRegistration.builder().id("mreg_102").mainEventId("me_inferno_2027")
                        .mainEventName("INFERNO 2027 – Annual College Culturals")
                        .studentId("usr_std_ananya").studentName("Ananya Deshmukh").registerNumber("711523205012")
                        .department("Information Technology").year("3rd Year").email("ananya.23it@sece.ac.in")
                        .phone("+91 98765 11223").entryTicketId("ME-ENTRY-INF27-4190")
                        .registrationStatus("confirmed").entryStatus("entered").entryTimestamp("2027-02-18 09:30 AM")
                        .entryStaffName("Karthik Narayanan").foodStatus("eligible")
                        .registrationDate("2027-01-16").build(),
                MainRegistration.builder().id("mreg_103").mainEventId("me_inferno_2027")
                        .mainEventName("INFERNO 2027 – Annual College Culturals")
                        .studentId("usr_std_siddharth").studentName("Siddharth Menon").registerNumber("711522106045")
                        .department("Electronics & Communication").year("4th Year").email("siddharth.22ec@sece.ac.in")
                        .phone("+91 98765 33445").entryTicketId("ME-ENTRY-INF27-8842")
                        .registrationStatus("confirmed").entryStatus("not_entered").foodStatus("eligible")
                        .registrationDate("2027-01-20").build()
        ));
    }

    private void seedSubRegistrations() {
        subRegistrationRepository.saveAll(List.of(
                SubRegistration.builder().id("sreg_201").parentMainEventId("me_inferno_2027").subEventId("se_dance_27")
                        .subEventName("Step Up – Inter-College Choreonite Dance Battle").venueName("Main Auditorium")
                        .eventDate("2027-02-18").studentId("usr_std_rahul").studentName("Rahul Sharma")
                        .registerNumber("711523104088").department("Computer Science & Engineering").email("rahul.23cs@sece.ac.in")
                        .ticketId("SE-TKT-DANCE-7812").registrationStatus("confirmed").attendanceStatus("present")
                        .attendedAt("2027-02-18 10:15 AM").registeredDate("2027-01-22").build(),
                SubRegistration.builder().id("sreg_202").parentMainEventId("me_inferno_2027").subEventId("se_bands_27")
                        .subEventName("Decibel Clash – Battle of the Rock & Fusion Bands").venueName("Open Air Theatre (OAT)")
                        .eventDate("2027-02-19").studentId("usr_std_rahul").studentName("Rahul Sharma")
                        .registerNumber("711523104088").department("Computer Science & Engineering").email("rahul.23cs@sece.ac.in")
                        .ticketId("SE-TKT-BAND-3391").registrationStatus("confirmed").attendanceStatus("not_marked")
                        .registeredDate("2027-01-24").build(),
                SubRegistration.builder().id("sreg_203").parentMainEventId("me_inferno_2027").subEventId("se_singing_27")
                        .subEventName("Voice of SECE – Solo Acoustic & Carnatic Singing").venueName("Sir C.V. Raman Seminar Hall A")
                        .eventDate("2027-02-18").studentId("usr_std_ananya").studentName("Ananya Deshmukh")
                        .registerNumber("711523205012").department("Information Technology").email("ananya.23it@sece.ac.in")
                        .ticketId("SE-TKT-SING-1109").registrationStatus("confirmed").attendanceStatus("present")
                        .attendedAt("2027-02-18 02:10 PM").registeredDate("2027-01-25").build(),
                SubRegistration.builder().id("sreg_204").parentMainEventId("me_inferno_2027").subEventId("se_photo_27")
                        .subEventName("Aperture Lens – Live Campus Photography Contest").venueName("Mechanical Drawing & Exhibition Studio")
                        .eventDate("2027-02-19").studentId("usr_std_siddharth").studentName("Siddharth Menon")
                        .registerNumber("711522106045").department("Electronics & Communication").email("siddharth.22ec@sece.ac.in")
                        .ticketId("SE-TKT-PHOTO-6643").registrationStatus("confirmed").attendanceStatus("not_marked")
                        .registeredDate("2027-01-28").build()
        ));
    }

    private void seedLogsAndNotifications() {
        entryLogRepository.saveAll(List.of(
                EntryLog.builder().id("elog_1").ticketId("ME-ENTRY-INF27-9481").studentName("Rahul Sharma")
                        .registerNumber("711523104088").mainEvent("INFERNO 2027").timestamp("2027-02-18 09:12 AM")
                        .status("Verified Entry").staffName("Karthik Narayanan").build(),
                EntryLog.builder().id("elog_2").ticketId("ME-ENTRY-INF27-4190").studentName("Ananya Deshmukh")
                        .registerNumber("711523205012").mainEvent("INFERNO 2027").timestamp("2027-02-18 09:30 AM")
                        .status("Verified Entry").staffName("Karthik Narayanan").build()
        ));

        foodLogRepository.save(FoodLog.builder().id("flog_1").ticketId("ME-ENTRY-INF27-9481").studentName("Rahul Sharma")
                .registerNumber("711523104088").timestamp("2027-02-18 01:25 PM")
                .status("Meal Distributed").staffName("Murugan S.").build());

        notificationRepository.saveAll(List.of(
                Notification.builder().id("notif_1").title("INFERNO 2027 Registration Confirmed")
                        .message("Your Main Event Entry QR pass #ME-ENTRY-INF27-9481 has been issued. Valid for college entry & lunch counter.")
                        .time("2 hours ago").type("success").role("all").read(false).build(),
                Notification.builder().id("notif_2").title("Venue Request Approved")
                        .message("Main Auditorium approved for Step Up Dance Battle on Feb 18.")
                        .time("Yesterday").type("info").role("event_manager").read(false).build(),
                Notification.builder().id("notif_3").title("New Event Manager Application")
                        .message("Prof. Vigneshwaran R. submitted an Event Manager registration request awaiting Super Admin approval.")
                        .time("1 day ago").type("warning").role("super_admin").read(false).build(),
                Notification.builder().id("notif_4").title("Venue Conflict Resolved")
                        .message("Treasure Hunt relocated to Basketball Arena with Super Admin clearance.")
                        .time("2 days ago").type("info").role("super_admin").read(true).build()
        ));
    }
}
