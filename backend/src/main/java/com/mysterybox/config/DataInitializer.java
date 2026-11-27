package com.mysterybox.config;

import com.mysterybox.entity.*;
import com.mysterybox.entity.Enums.*;
import com.mysterybox.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the demo accounts and the three sample cases the first time the application starts
 * (only when the database has no case yet). Disable with mysterybox.seed.enabled=false.
 */
@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final MysteryCaseRepository cases;
    private final SuspectRepository suspects;
    private final EvidenceRepository evidence;
    private final PuzzleRepository puzzles;
    private final HintRepository hints;
    private final CaseSolutionRepository solutions;
    private final PasswordEncoder encoder;

    @Value("${mysterybox.seed.enabled:true}") private boolean enabled;
    @Value("${mysterybox.seed.admin-password:Admin123!}") private String adminPassword;
    @Value("${mysterybox.seed.demo-password:Detective123!}") private String demoPassword;

    public DataInitializer(UserRepository users, MysteryCaseRepository cases, SuspectRepository suspects,
                           EvidenceRepository evidence, PuzzleRepository puzzles, HintRepository hints,
                           CaseSolutionRepository solutions, PasswordEncoder encoder) {
        this.users = users;
        this.cases = cases;
        this.suspects = suspects;
        this.evidence = evidence;
        this.puzzles = puzzles;
        this.hints = hints;
        this.solutions = solutions;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (!enabled) return;
        User admin = users.findByUsername("admin").orElseGet(() -> createUser("admin", "admin@mysterybox.local", adminPassword, Role.ADMIN));
        users.findByUsername("detective").orElseGet(() -> createUser("detective", "detective@mysterybox.local", demoPassword, Role.USER));
        if (cases.count() > 0) return;
        midnightRoom(admin);
        missingPainting(admin);
        lastMessage(admin);
        System.out.println(">>> MysteryBox sample data created. Admin: admin / " + adminPassword
                + "  |  Demo player: detective / " + demoPassword);
    }

    // =====================================================================================
    // CASE 1 - THE MIDNIGHT ROOM
    // =====================================================================================
    private void midnightRoom(User creator) {
        MysteryCase c = newCase(creator, "The Midnight Room",
                "Lord Edmund Hale is found dead in his study, the door locked from the inside. Five people were under the roof of Blackwood Manor that night, and each of them swears they never set foot in that room.",
                Category.MURDER, Difficulty.MEDIUM, 60, "Blackwood Manor, Yorkshire", "12 October 1934, 00:15", "midnight-room",
                """
                Blackwood Manor stood silent under a cold October rain. Downstairs, twenty guests had spent the evening listening to Lady Margaret Hale play the piano, drinking and gossiping about the stock market. Upstairs, in his study, Lord Edmund Hale had asked not to be disturbed.

                At a quarter past midnight, the butler, Arthur Pym, knocked at the study door and got no answer. The door was locked. Pym and a footman broke it open and found Lord Hale slumped over his desk, dead. The key was in the lock, on the inside. The windows were latched. There was no sign of a struggle.

                The local inspector declared it a heart attack. You, sent by the Yorkshire Constabulary's special archive, are not so sure: a man who has just announced he will "settle accounts with everyone" does not simply die of natural causes.
                """,
                """
                VICTIM: Lord Edmund Hale, 63, industrialist and collector of rare books. Widower of no one, husband of Margaret, uncle of Julian. Known for a sharp temper and a sharper memory for debts.

                TIMELINE FROM THE POLICE REPORT:
                - 21:30  Lady Margaret begins to play for the guests in the drawing room.
                - 22:00  Pym fills the decanter in the study and watches Lord Hale drink a glass.
                - 23:20  Pym brings coffee to the study door and hears two voices.
                - 00:15  Pym forces the door and finds the body.

                The inspector has the decanter and the glass sent to the laboratory.
                """,
                """
                Find out who entered the study and when.
                Discover the real cause of death.
                Understand how a man can die in a room locked from the inside.
                Name the culprit and their motive.
                """);

        Suspect margaret = suspect(c, "Lady Margaret Hale", 52, "Wife of the victim", "Wife",
                "Elegant, controlled and rarely seen without her pearls. She has managed the household accounts for thirty years.",
                "She would inherit the entire estate, and she had learned that Edmund planned to change his will.",
                "Playing the piano for twenty guests from 21:30 until midnight, in full view of the drawing room.");
        Suspect julian = suspect(c, "Julian Hale", 29, "Nephew, gambler", "Nephew",
                "Charming, careless and always short of money. He was Lord Hale's declared heir until two years ago.",
                "Gambling debts of four thousand pounds. His uncle had refused to pay them again.",
                "In the billiard room with two guests from 22:00 until midnight.");
        Suspect lang = suspect(c, "Dr. Victor Lang", 58, "Family physician", "Personal physician and old friend",
                "A respected doctor with a warm voice and steady hands. He treated Lord Hale's heart for ten years and also managed the medical fund of the Hale Charity Hospital.",
                "Lord Hale had discovered irregularities in the charity hospital's accounts and wanted to report them.",
                "Says he left the manor at eleven o'clock sharp to attend a patient in the village, and that he did not enter the study after dinner.");
        Suspect clara = suspect(c, "Clara Voss", 34, "Private secretary", "Employee",
                "Efficient and quiet. She knows every paper in the house and every secret in the filing cabinet.",
                "Lord Hale had decided to dismiss her the next morning.",
                "Typing letters in the library, delivered them to the study at 21:30, then went upstairs at 23:30.");
        Suspect pym = suspect(c, "Arthur Pym", 61, "Butler", "Employee of 30 years",
                "Loyal, observant and unshakably polite. He found the body and forced the door.",
                "No obvious motive. Lord Hale left him a small legacy, but he had served the family for thirty years.",
                "Serving guests in the drawing room all evening, except for brief trips to the study at 22:00 and 23:20.");

        Evidence e1 = evidence(c, null, "Police report", EvidenceType.REPORT, true,
                "Inspector's report, Blackwood Manor.\n\nThe body of Lord Edmund Hale was found at 00:15 in the study by the butler. The door was locked from the inside, the key still in the lock. The windows were latched. No sign of struggle or forced entry. The body was slumped at the desk. The coroner estimates death between 23:55 and 00:30. A decanter of brandy and a glass were sent to the laboratory for analysis.");
        Evidence e2 = evidence(c, null, "Photograph of the study", EvidenceType.PHOTO, true,
                "Black-and-white photograph taken at 00:40. The study is in perfect order: an oak desk, a leather armchair, shelves of rare books. On the desk: a brandy decanter, one crystal glass (empty) and a small desk drawer with a four-digit combination lock. In the fireplace ash lies a half-burnt scrap of paper covered in strange letters: WKH GRFWRU ZDV KHUH.");
        Evidence e3 = evidence(c, null, "Lord Hale's diary - last page", EvidenceType.DOCUMENT, true,
                "11 October.\n\nTomorrow I shall settle accounts with everyone. Clara goes: there are limits to discretion. Julian's debts will not be paid again. And then there is the matter of the ledger, which I will bring before the Board on Monday; I will not say more until I have the papers in front of me.\n\nI keep everything important in the desk drawer. I never forget the combination, because it is the day I married Margaret: month first, then day. The 14th of June.");
        Evidence e4 = evidence(c, lang, "Dr. Lang's statement", EvidenceType.WITNESS_STATEMENT, true,
                "\"I dined at the manor as I often do. I said goodnight to Edmund after the cheese, and I left Blackwood at eleven o'clock sharp. A patient in the village was expecting me. I did not set foot in the study after dinner. I am shocked, truly shocked, by this news.\"\n\n- Dr. Victor Lang, taken by Inspector Marsh at 01:30.");
        Evidence e5 = evidence(c, pym, "Pym's statement", EvidenceType.WITNESS_STATEMENT, true,
                "\"I filled his lordship's decanter with fresh brandy at ten o'clock and watched him drink a glass. He was in excellent health. At twenty past eleven I brought coffee to the study door: his lordship said 'not now' and I heard Dr. Lang's voice inside. Around five to midnight I heard the key turn from the inside. At a quarter past twelve he did not answer my knock, so I broke the door.\"\n\n- Arthur Pym.");
        Evidence e6 = evidence(c, margaret, "Guest list and evening programme", EvidenceType.DOCUMENT, true,
                "Programme of the evening, October 11.\n\n21:30  Lady Hale plays in the drawing room (twenty guests)\n22:00  Billiards for the gentlemen\n23:00  Coffee and liqueurs\n00:00  Guests depart\n\nNote: Lady Hale did not leave the piano until midnight. Mr. Julian Hale was seen in the billiard room by Colonel Ward and Mr. Price.");
        Evidence gate = evidence(c, lang, "Gatehouse logbook", EvidenceType.DOCUMENT, false,
                "Night porter's logbook, Blackwood Manor gates, October 11.\n\n20:40  IN   Dr. Lang (Daimler)\n20:55  IN   Colonel Ward\n23:50  OUT  Dr. Lang (Daimler)\n00:05  OUT  Colonel Ward\n\nNight porter's remark: \"Nobody else left before midnight. The doctor drove out rather fast.\"");
        Evidence lab = evidence(c, lang, "Laboratory report - the decanter", EvidenceType.REPORT, false,
                "Analysis of the brandy decanter, glass and water jug.\n\nThe brandy decanter and the glass both contain a high concentration of tincture of digitalis (foxglove extract). The water jug is clean. The dose is consistent with a fatal poisoning: symptoms (dizziness, nausea, heart failure) appear 20 to 40 minutes after drinking.");
        Evidence ledger = evidence(c, lang, "Torn medical ledger", EvidenceType.DOCUMENT, false,
                "Pages from the Hale Charity Hospital medical fund ledger, found in the locked drawer.\n\nSeveral entries are circled in red ink: payments of 3,000 pounds to patients who do not exist, approved by Dr. V. Lang. In the margin, in Lord Hale's hand: \"Report to the Board on Monday. Tell no one. - E.H.\"");
        Evidence coroner = evidence(c, null, "Coroner's supplementary report", EvidenceType.REPORT, false,
                "Supplementary notes of the coroner.\n\nA man who has taken digitalis feels faint within half an hour and may wish to be alone, or to avoid any further visit. The key was found in the lock on the INSIDE, turned from within. There is no evidence that anyone else was in the room at the time of death. In other words: the room was locked by Lord Hale himself.");
        Evidence search = evidence(c, lang, "Police search of Dr. Lang's car", EvidenceType.OBJECT, false,
                "Search of the Daimler belonging to Dr. Lang, carried out the next morning.\n\nIn his medical bag: a half-empty bottle of tincture of digitalis, bearing the stamp of his own practice.");

        puzzle(c, 1, PuzzleType.CIPHER, "The Scrap in the Fireplace",
                "Among the ashes the police found a half-burnt scrap of paper in Lord Hale's handwriting. The letters make no sense, but Lord Hale was a classical scholar who admired Julius Caesar.",
                "Every letter was shifted by the same number of places in the alphabet. Find the shift and type the original message.",
                text("ciphertext", "WKH GRFWRU ZDV KHUH"), "the doctor was here", 100, gate, false,
                "Think of the famous emperor's cipher: each letter is replaced by another one a fixed distance away.",
                "The shift is small, fewer than five places. Try moving every letter backwards.",
                "Shift every letter 3 places back: W becomes T, K becomes H, H becomes E. The first word is THE.");
        puzzle(c, 2, PuzzleType.QUESTION, "The Gatehouse Logbook",
                "Dr. Lang's statement says he left the manor at eleven o'clock. The night porter keeps a logbook of every vehicle that leaves the grounds.",
                "Using the Gatehouse logbook, enter the time (24-hour format, HH:MM) at which Dr. Lang's car left the grounds.",
                null, "23:50|2350|11:50pm", 100, lab, false,
                "Open the Gatehouse logbook in your evidence archive.",
                "Dr. Lang drives a Daimler. Find the line marked OUT.",
                "It left ten minutes before midnight.");
        puzzle(c, 3, PuzzleType.CODE, "The Locked Drawer",
                "Lord Hale's desk drawer has a four-digit combination lock. His diary explains how he chose the code.",
                "Enter the 4-digit code (month then day, two digits each).",
                null, "0614", 100, ledger, false,
                "Read the last page of Lord Hale's diary carefully: the code is a date.",
                "It is the date he married Margaret: the 14th of June.",
                "Month first, then day, two digits each: 06 and 14.");
        puzzle(c, 4, PuzzleType.TIMELINE, "The Last Hours",
                "Reconstruct the night. Pym's statement, the evening programme and the gatehouse logbook give you exact times.",
                "Put the events in the order they happened, earliest first. Use the arrows to move them.",
                data("events", "Lord Hale locks himself in the study", "Pym forces the door and finds Lord Hale dead",
                        "Dr. Lang's Daimler drives out of the gates", "Dr. Lang visits Lord Hale in the study",
                        "Lady Margaret begins playing the piano for the guests"),
                "5,4,3,1,2", 150, coroner, false,
                "Pym's statement and the Gatehouse logbook give several exact times.",
                "The recital began at 21:30, the car left at 23:50 and the body was found at 00:15.",
                "The door was locked from the inside after the doctor's car had left, around five to midnight.");
        puzzle(c, 5, PuzzleType.LOGIC, "Who Touched the Decanter?",
                "The laboratory found digitalis in the decanter and the glass. At 22:00 Pym filled the decanter with fresh brandy and watched Lord Hale drink a glass of it, unharmed. So the poison was added after 22:00 and before Lord Hale's death.\n\nBetween 22:00 and 23:55: Lady Margaret played the piano before twenty guests. Julian was in the billiard room with two guests. Clara delivered her letters at 21:30 and went upstairs at 23:30 without returning. Pym served in the drawing room, except for two quick trips to the study door. Dr. Lang visited Lord Hale in the study at 23:20.",
                "Only one suspect could have added the poison. Choose that suspect.",
                data("options", "Lady Margaret Hale", "Julian Hale", "Dr. Victor Lang", "Clara Voss", "Arthur Pym"),
                "Dr. Victor Lang", 150, search, false,
                "The poison was added AFTER 22:00, when the brandy was still safe.",
                "Check who was in the study between 22:00 and 23:55, and who has an alibi for the whole time.",
                "Only one suspect entered the study after 22:00, and he lied about it.");
        puzzle(c, 6, PuzzleType.COMBINATION, "The Whole Truth",
                "Combine what you know: the laboratory found a substance in the decanter, and one person entered the study and then drove out of the gates at 23:50.",
                "Type the substance found in the decanter, then the surname of the poisoner. Example: arsenic Smith.",
                null, "digitalis lang|lang digitalis", 200, null, true,
                "The laboratory report names the poison.",
                "The medical name of foxglove extract begins with \"digit\".",
                "The answer has two words: digitalis and the doctor's surname.");

        solution(c, lang, "Dr. Lang had been stealing from the Hale Charity Hospital fund. Lord Hale found the ledger and planned to expose him before the Board on Monday.",
                """
                Dr. Victor Lang visited Lord Hale in the study at 23:20 and, while Lord Hale was distracted, poured tincture of digitalis into the brandy decanter. He then lied to the police, claiming he had left at eleven and never entered the study after dinner; the gatehouse logbook proves his car left at 23:50 and Pym heard his voice at 23:20.

                The locked room was never a trick. Lord Hale felt dizzy and ill soon after the doctor left, and locked the door himself around five to midnight to be left alone. He died of digitalis poisoning behind a door that nobody else had locked. The poison was already in the decanter, so the killer did not even need to be in the room.

                The motive was the charity fund ledger, found in the locked drawer, which proved Dr. Lang had stolen thousands from patients who did not exist. The bottle of digitalis tincture was found in his medical bag.
                """);
        publish(c);
    }

    // =====================================================================================
    // CASE 2 - THE MISSING PAINTING
    // =====================================================================================
    private void missingPainting(User creator) {
        MysteryCase c = newCase(creator, "The Missing Painting",
                "During the opening night of a gallery retrospective, the star painting disappears while the lights are out. Everyone has an alibi, but one small detail does not fit.",
                Category.THEFT, Difficulty.EASY, 45, "Galerie Aurelian, Lyon", "14 June, 21:40", "missing-painting",
                """
                The Galerie Aurelian was packed for the opening of the retrospective of Élise Marchand, a painter who died forgotten and became famous too late. Two hundred guests drank champagne under the lamps. The centerpiece, "The Lantern Bearer", was kept in the closed Room 3 until the toast at 21:40, estimated at 4.2 million euros.

                At 21:10 the lights went out. Five minutes later they came back on and the guests applauded, thinking it was part of the show. At 21:40 the curator opened Room 3 for the unveiling. The frame was empty.

                The police believe the theft was prepared, and that the thief used the blackout. You have a night's worth of statements, five suspects with solid alibis, and a feeling that somebody is lying about something very small.
                """,
                """
                THE PAINTING: "The Lantern Bearer", oil on canvas, 1921, by Élise Marchand. Estimated value 4.2 million euros. Hung in Room 3, behind a locked panel.

                THE GALLERY: The Galerie Aurelian was founded in 1986. Room 3 ("Light and Shadow") holds twelve paintings. The service door at the end of the corridor opens onto a small alley.

                THE NIGHT: Heavy rain started at 20:00. All terrace doors were locked at that hour. During the 5-minute blackout the cameras and the alarm on the painting were off.
                """,
                """
                Establish exactly when the theft could have happened.
                Find how the thief left the building.
                Discover which alibi is false.
                Name the thief.
                """);

        Suspect helene = suspect(c, "Hélène Dubois", 47, "Gallery curator", "Organiser of the exhibition",
                "Perfectionist, elegant and tense. She spent two years preparing this exhibition and has a lot to lose.",
                "The gallery is in financial difficulty, and the insurance would pay out four million.",
                "In the VIP lounge with the mayor and two councillors for the whole blackout.");
        Suspect marc = suspect(c, "Marc Lefort", 39, "Head of security", "Guards the gallery",
                "Ex-military, methodical and proud of his system. Insists nothing was ever stolen on his watch.",
                "He owes money to a private lender.",
                "In the control room, visible on the monitors with two colleagues, until the lights returned.");
        Suspect kroll = suspect(c, "Sebastian Kroll", 55, "Art dealer", "Private collector and dealer",
                "Silver hair, a perfect suit, a very expensive cigar. Has been circling this painting for years.",
                "He offered three million euros for the painting last year; the gallery refused. A private buyer is waiting.",
                "Says he spent the whole blackout alone on the terrace, enjoying a cigar and the night air.");
        Suspect tomas = suspect(c, "Tomas Reyes", 26, "Catering waiter", "Hired for the evening",
                "Young, nervous, and was reprimanded earlier that evening for dropping a tray.",
                "None that is obvious. He was angry at being reprimanded.",
                "In the kitchen with three colleagues during the whole blackout.");
        Suspect rosalind = suspect(c, "Lady Rosalind Ashby", 68, "Patron of the gallery", "Main donor",
                "Gracious, sharp-tongued and extremely rich. She funded the retrospective.",
                "Her family claims the painting was sold unfairly in 1950 and should be theirs.",
                "On stage giving a speech in front of 200 guests from 21:05 to 21:20.");

        Evidence e1 = evidence(c, null, "Security incident report", EvidenceType.REPORT, true,
                "Police incident report, Galerie Aurelian.\n\nThe painting \"The Lantern Bearer\" was found missing at 21:40 when the curator opened Room 3. The locked panel was open, without forced entry. A power failure disabled the cameras and the painting's alarm for a few minutes during the evening. No guest left through the main entrance with a large object.");
        Evidence e2 = evidence(c, marc, "Security logbook (Marc Lefort)", EvidenceType.DOCUMENT, true,
                "Handwritten security logbook, June 14.\n\n19:00  Doors open\n20:00  Heavy rain. Terrace doors CLOSED AND LOCKED.\n21:10  Power failure. All cameras and alarms off.\n21:15  Power restored. Systems back online.\n21:40  Painting discovered missing.\n\nNote: the terrace remained locked all night. Nobody asked for the key.");
        Evidence e3 = evidence(c, null, "Gallery brochure and staff memo", EvidenceType.DOCUMENT, true,
                "BROCHURE: Galerie Aurelian, founded in 1986. Room 3, \"Light and Shadow\", twelve paintings.\n\nSTAFF MEMO #14: The service door code has been changed. The new code is the number of paintings in Room 3 followed by the last two digits of the year the gallery was founded. Please do not write it anywhere.");
        Evidence e4 = evidence(c, null, "Statements of the suspects", EvidenceType.WITNESS_STATEMENT, true,
                "Summary of statements.\n\nHélène Dubois: VIP lounge with the mayor.\nMarc Lefort: control room, cameras.\nSebastian Kroll: \"I stood on the terrace for the entire blackout, enjoying my cigar. I saw nothing.\"\nTomas Reyes: kitchen with three colleagues.\nLady Ashby: delivering her speech on stage from 21:05 to 21:20 before 200 guests.");
        Evidence breaker = evidence(c, null, "Breaker room report", EvidenceType.REPORT, false,
                "The main breaker in the basement was switched off by hand, not tripped by a fault. The cabinet had not been forced: the technician admits he left the key in the lock since the afternoon. Anyone who knew about it could have used it.");
        Evidence doorlog = evidence(c, null, "Service door access log", EvidenceType.DOCUMENT, false,
                "Electronic keypad log of the service door.\n\n21:12  Door opened with the correct code.\n21:19  Door closed.\n\nA battery-powered camera in the alley recorded a white van parked at 21:12 and leaving at 21:20.");
        Evidence rental = evidence(c, null, "Van rental contract", EvidenceType.DOCUMENT, false,
                "Rental contract found by the police: a white van rented on June 14 at 16:00 by \"S.K. Fine Arts Ltd\" and returned the next morning. The only name on the contract is a post-office box.");
        Evidence cloak = evidence(c, kroll, "Cloakroom attendant's statement", EvidenceType.WITNESS_STATEMENT, false,
                "\"Mr. Kroll collected his coat and a long flat bag at 21:03. I saw him walk toward the service corridor. He came back at 21:25 without the bag, and his shoes were soaking wet.\"\n\n- Cloakroom attendant, interviewed on June 15.");
        Evidence recovery = evidence(c, kroll, "Police note: recovery", EvidenceType.REPORT, false,
                "Acting on the rental contract, police found \"The Lantern Bearer\" wrapped in a coat, in a storage unit rented by Sebastian Kroll. The service door log was matched to his movements.");

        puzzle(c, 1, PuzzleType.QUESTION, "The Dark Minutes",
                "The theft happened during the blackout. To know how much time the thief had, you must know exactly when the lights went out.",
                "Using the security logbook, enter the time (HH:MM) at which the power failure started.",
                null, "21:10|2110|9:10pm", 100, breaker, false,
                "Open the security logbook in your archive.",
                "Look for the entry that says \"Power failure\".",
                "The blackout started ten minutes after nine in the evening.");
        puzzle(c, 2, PuzzleType.CODE, "The Service Door",
                "The thief left through the service door, which is protected by a keypad. The staff memo explains how the code is formed.",
                "Enter the 4-digit code of the service door.",
                null, "1286", 100, doorlog, false,
                "The memo mentions two numbers. Find both in the brochure.",
                "Room 3 holds twelve paintings; the gallery was founded in 1986.",
                "Write 12, then the last two digits of 1986: 86.");
        puzzle(c, 3, PuzzleType.CIPHER, "The Note in the Cloakroom",
                "A crumpled note was found in the cloakroom bin. It was written in a hurry, in code. The writer shifted every letter by the same number of places.",
                "Find the shift and type the original message.",
                text("ciphertext", "CHU DHPAZ ILOPUK AOL VWLYH"), "van waits behind the opera", 100, rental, false,
                "It is a Caesar cipher: each letter is moved by a fixed number of places.",
                "The shift is 7. Decode by moving each letter 7 places backwards.",
                "The first word is a vehicle: C becomes V, H becomes A, U becomes N.");
        puzzle(c, 4, PuzzleType.LOGIC, "The Alibi That Does Not Fit",
                "Check the alibis. Hélène was in the VIP lounge with the mayor. Marc was visible on the control-room monitors. Tomas was in the kitchen with three colleagues. Lady Ashby was on stage before 200 guests. Sebastian Kroll says he spent the blackout on the terrace. But the security logbook records that the terrace was locked at 20:00 because of the rain and stayed locked all night.",
                "One alibi cannot be true. Whose?",
                data("options", "Hélène Dubois", "Marc Lefort", "Sebastian Kroll", "Tomas Reyes", "Lady Rosalind Ashby"),
                "Sebastian Kroll", 150, cloak, false,
                "Four alibis are confirmed by other people. One is not.",
                "Reread the logbook: what happened to the terrace at 20:00?",
                "You cannot spend an evening on a terrace that is locked.");
        puzzle(c, 5, PuzzleType.TIMELINE, "Reconstruct the Theft",
                "Use the logbook, the service door log and the statements to rebuild the timing of the theft.",
                "Put the events in the order they happened, earliest first. Use the arrows to move them.",
                data("events", "The painting is discovered missing", "The service door is opened",
                        "Lady Ashby begins her speech", "The main breaker is switched off", "Power is restored"),
                "3,4,2,5,1", 150, recovery, false,
                "Lady Ashby's speech began at 21:05.",
                "The breaker went off at 21:10, the door opened at 21:12 and the power returned at 21:15.",
                "The theft was discovered last, at 21:40.");
        puzzle(c, 6, PuzzleType.COMBINATION, "The Whole Picture",
                "You know who stole the painting, and the service door log tells you exactly when the thief came back in.",
                "Type the thief's surname followed by the time (HH:MM) the service door was closed again. Example: Smith 20:45.",
                null, "kroll 21:19|kroll 2119", 200, null, true,
                "The surname is the person whose alibi fell apart.",
                "Check the service door access log for the closing time.",
                "The door was closed at 21:19.");

        solution(c, kroll, "Sebastian Kroll wanted the painting for a private buyer after the gallery refused to sell it to him for three million euros.",
                """
                Sebastian Kroll had prepared the theft carefully. He rented a white van under the name "S.K. Fine Arts Ltd", took the technician's forgotten key to switch off the main breaker at 21:10, and used the 5-minute blackout to open the locked panel and take the painting. He left by the service door, opened at 21:12 with a code any employee could guess from the brochure, and loaded the canvas into the van parked in the alley.

                His alibi was the weak point. He claimed to have spent the blackout alone on the terrace, but the terrace had been locked since 20:00 because of the rain. The cloakroom attendant saw him collect a long flat bag at 21:03 and return at 21:25 with wet shoes.

                Everyone else's alibi was confirmed by other people. Kroll's was the only one that nobody could confirm, because it could not have been true.
                """);
        publish(c);
    }

    // =====================================================================================
    // CASE 3 - THE LAST MESSAGE
    // =====================================================================================
    private void lastMessage(User creator) {
        MysteryCase c = newCase(creator, "The Last Message",
                "Minutes before he vanishes from a remote observatory, an astronomer's phone sends a strange message to his sister. She is certain her brother did not write it. You must decide who did.",
                Category.DISAPPEARANCE, Difficulty.HARD, 90, "Harrowgate Observatory, Scotland", "3 March, 23:41", "last-message",
                """
                Harrowgate Observatory sits on a windswept hill, three miles from the nearest village. On the night of 3 March, Dr. Elias Marsh, the observatory's most promising astronomer, was working late in Dome 3.

                At 23:41, his sister Nora received a text from his phone: "I need to get away for a while. Don't look for me. Elias." At 23:55 the night caretaker found the door of Dome 3 open, Elias's coat on the floor, and no sign of the man. His car was still in the car park.

                The police suspect a voluntary disappearance. Nora does not. Her brother would never leave without his research, and he would never have written that message. She has asked you to find out what happened in the hour before the last message was sent.
                """,
                """
                MISSING PERSON: Dr. Elias Marsh, 38, astronomer. Friendly, meticulous and a little stubborn. Currently preparing a paper on a new survey of variable stars.

                THE OBSERVATORY: Dome 3 (Elias's workplace) and the East Wing (laboratories, badge access only) are in the same complex. The old stone cistern beneath Dome 3 has been sealed for years.

                WHAT IS KNOWN:
                - 23:30  Raised voices are heard from Dome 3.
                - 23:41  The text message is sent from Elias's phone.
                - 23:55  The caretaker finds Dome 3 open and the coat on the floor.
                """,
                """
                Understand where and when the message was sent.
                Work out whether Elias wrote it himself.
                Find out where Elias is.
                Identify who is behind the disappearance.
                """);

        Suspect nora = suspect(c, "Nora Marsh", 36, "Nurse", "Sister of the missing man",
                "Practical, direct and exhausted. She raised Elias after their parents died.",
                "Elias had recently decided to sell the family house, which she hoped to keep.",
                "On night shift at St. Andrew's Hospital, confirmed by the ward log.");
        Suspect ines = suspect(c, "Dr. Ines Calder", 41, "Astrophysicist", "Colleague and co-author",
                "Brilliant, ambitious, always impeccably polite. She has co-authored every paper Elias wrote in the last four years.",
                "Elias had found that parts of her dataset did not match the raw telescope logs.",
                "Says she left the observatory at 22:30 and spent the night at home.");
        Suspect felix = suspect(c, "Felix Armitage", 57, "Observatory director", "Elias's superior",
                "Smooth, cautious and obsessed with funding. He wants no scandal before the next grant review.",
                "A scandal about falsified research would cost the observatory its funding.",
                "In a video-call board dinner, visible on camera until midnight.");
        Suspect tobias = suspect(c, "Tobias Reed", 48, "Night caretaker", "Employee",
                "Gruff, practical, knows every corridor of the observatory. He found the open dome.",
                "He owes money and Elias once reported him for sleeping on duty.",
                "Doing rounds until 23:40, then at the gate booth, visible on the gate camera from 23:40.");
        Suspect mira = suspect(c, "Mira Okoye", 25, "PhD student", "Elias's student",
                "Shy and hard-working. She says Elias is the only supervisor who ever listened to her.",
                "Elias refused to credit her in his latest paper.",
                "In her dorm room; the electronic door log shows her entering at 22:58 and not leaving until morning.");

        Evidence e1 = evidence(c, null, "Missing person report", EvidenceType.REPORT, true,
                "Report filed by Nora Marsh at 02:30.\n\nDr. Elias Marsh was last seen alive at about 23:30 in Dome 3. His coat was found on the floor at 23:55, with his wallet inside. His car is still in the car park. His mobile phone is missing.");
        Evidence e2 = evidence(c, null, "The last message", EvidenceType.MESSAGE, true,
                "From: Elias (mobile)\nTo: Nora\nTime: 23:41\n\n\"I need to get away for a while. Don't look for me. Elias\"\n\nNora's note: \"He has never written to me like this. Never.\"");
        Evidence e3 = evidence(c, null, "Previous messages from Elias to Nora", EvidenceType.MESSAGE, true,
                "Messages from Elias to Nora, the last two weeks.\n\n\"Running late, save me some dinner. - Eli\"\n\"Cloud cover tonight, early finish! - Eli\"\n\"Don't forget the lasagna recipe. - Eli\"\n\"Call me when you're off shift. - Eli\"");
        Evidence e4 = evidence(c, tobias, "Tobias Reed's statement", EvidenceType.WITNESS_STATEMENT, true,
                "\"At 23:30, on my rounds, I heard raised voices in Dome 3. I did not open the door: it's not my business. I went on to the gate booth, and at 23:55 I came back and found the dome open, the coat on the floor, and no one inside.\"\n\n- Tobias Reed.");
        Evidence e5 = evidence(c, felix, "Board dinner minutes", EvidenceType.DOCUMENT, true,
                "Minutes of the board dinner, held by video call.\n\nParticipants present on camera from 21:30 until the call ended at 00:00, including Director Felix Armitage. No one left the call.");
        Evidence e6 = evidence(c, null, "Staff directory and observatory map", EvidenceType.DOCUMENT, true,
                "STAFF DIRECTORY (extract)\n\nMarsh, Elias: Dome 3, locker 21.\nCalder, Ines: East Wing, lab 2, locker 7.\nOkoye, Mira: library, locker 15.\n\nMAP NOTE: The East Wing has a single entrance, controlled by an electronic badge reader. The old cistern lies beneath Dome 3.");
        Evidence carrier = evidence(c, null, "Mobile carrier data", EvidenceType.DOCUMENT, false,
                "Carrier log for Elias's phone, March 3.\n\n23:41  Text message sent to Nora. Connected to the East Wing antenna.\n23:44  Phone switched off.\n\nThe East Wing is about 200 metres from Dome 3.");
        Evidence laptop = evidence(c, ines, "Elias's laptop - unsent email", EvidenceType.MESSAGE, false,
                "Draft email found on Elias's laptop, addressed to the editor of the journal.\n\n\"Dear Editor, I must withdraw my name from the survey paper. While checking the raw telescope logs I found that several measurements in Dr. Calder's dataset do not exist in the original data. I cannot sign a paper built on numbers that were never recorded. I will inform the Director tomorrow.\"");
        Evidence cistern = evidence(c, null, "Rescue report and badge log", EvidenceType.REPORT, false,
                "Police report, March 4.\n\nDr. Elias Marsh was found alive, dehydrated, in the old cistern beneath Dome 3. The hatch was bolted from the outside.\n\nEAST WING BADGE LOG: Badge 4417 (Dr. I. Calder) entered at 23:36 and left at 23:44. No other badge was used between 23:00 and 00:30.");
        Evidence testimony = evidence(c, null, "Elias's testimony", EvidenceType.WITNESS_STATEMENT, false,
                "Statement of Dr. Elias Marsh, hospital, March 4.\n\n\"I was arguing with a colleague in Dome 3 about my findings in the dataset. I turned back to the telescope and was struck from behind. I woke up in the dark. I never saw who hit me.\"");
        Evidence locker = evidence(c, ines, "Search of Dr. Calder's locker", EvidenceType.OBJECT, false,
                "Search of locker 7, East Wing.\n\nElias's mobile phone, switched off and wrapped in a lab coat. Next to it: a printout of Elias's text messages to his sister.");

        puzzle(c, 1, PuzzleType.QUESTION, "Signed, Elias",
                "The last message is signed \"Elias\". Nora insists her brother would never write it that way. Compare it with his usual messages.",
                "How does Elias sign every message to Nora? Enter the name he uses.",
                null, "Eli|- Eli", 100, carrier, false,
                "Open Elias's previous messages to Nora.",
                "The signature is a short form of his name.",
                "Three letters: E, L, I.");
        puzzle(c, 2, PuzzleType.CODE, "The Locked Laptop",
                "Elias's laptop is protected by a PIN. The police found a note on his desk: \"My PIN is where I work, then where I keep my things: dome number, then locker number.\"",
                "Enter the PIN (the dome number followed by the locker number, without spaces).",
                null, "321", 100, laptop, false,
                "The staff directory lists where each person works and keeps things.",
                "Elias works in Dome 3 and uses locker 21.",
                "Write 3, then 21.");
        puzzle(c, 3, PuzzleType.CIPHER, "The Code Under the Keyboard",
                "Under Elias's keyboard the police found a sheet with a line of strange letters, written in the last hour of his work. He loved simple ciphers.",
                "Every letter was shifted by the same number of places. Find the shift and type the original message.",
                text("ciphertext", "GMWXIVR YRHIV HSQI XLVII"), "cistern under dome three", 150, cistern, false,
                "It is a Caesar cipher: each letter was moved by a fixed number of places.",
                "The shift is 4. Move every letter 4 places backwards.",
                "The first word starts with C and is a place where water is stored underground.");
        puzzle(c, 4, PuzzleType.TIMELINE, "The Last Hour",
                "Now that Elias has been found, reconstruct the hour. Use Tobias's statement, the carrier data, the badge log and the board minutes.",
                "Put the events in the order they happened, earliest first. Use the arrows to move them.",
                data("events", "Tobias finds Dome 3 open and the coat on the floor", "Dr. Calder's badge opens the East Wing door",
                        "Elias's phone sends the message to Nora", "The board video call ends",
                        "Raised voices are heard coming from Dome 3"),
                "5,2,3,1,4", 150, testimony, false,
                "Each statement and log in your archive contains exact times.",
                "Voices at 23:30, the message at 23:41, the dome found open at 23:55.",
                "The badge entered the East Wing at 23:36 and the board call ended at midnight.");
        puzzle(c, 5, PuzzleType.LOGIC, "Who Typed the Message?",
                "The message was sent at 23:41 from the East Wing, and the East Wing has a single badge-controlled entrance. Between 23:00 and 00:30 only one badge was used there. Nora was at the hospital, confirmed by the ward log. Felix was on camera in the board call until midnight. Tobias was at the gate booth on camera from 23:40. Mira's dorm door log shows she never left her room after 22:58.",
                "Who sent the message from Elias's phone?",
                data("options", "Nora Marsh", "Dr. Ines Calder", "Felix Armitage", "Tobias Reed", "Mira Okoye"),
                "Dr. Ines Calder", 200, locker, false,
                "The message was sent from inside the East Wing at 23:41.",
                "Check whose alibi is confirmed, and whose badge entered the East Wing.",
                "Everyone else was somewhere that is recorded.");
        puzzle(c, 6, PuzzleType.COMBINATION, "The Final Piece",
                "You know where Elias was kept, and you know who locked him in. Combine both facts.",
                "Type the place where Elias was held, then the surname of the person who locked him there. Example: warehouse Smith.",
                null, "cistern calder|calder cistern|the cistern calder", 250, null, true,
                "The place is in the coded note found under his keyboard.",
                "It is the underground water tank beneath Dome 3.",
                "Two words: cistern and the astrophysicist's surname.");

        solution(c, ines, "Elias had discovered that Dr. Calder had fabricated part of her dataset, and was about to withdraw his name from the paper and tell the Director.",
                """
                At about 23:30, Elias confronted Dr. Ines Calder in Dome 3 about the data that did not match the raw telescope logs. She struck him from behind, bolted him into the old cistern beneath the dome, and took his phone.

                To make everyone believe he had left voluntarily, she went to the East Wing and, at 23:41, sent his sister a farewell message from his phone. She made one mistake: she signed it "Elias", the way his colleagues call him, instead of "Eli", the way he always signed to Nora. The carrier data placed the phone in the East Wing, where only her badge was used between 23:36 and 23:44.

                Nobody else could have sent it: Nora was at the hospital, Felix was on camera, Tobias was at the gate, and Mira had not left her room. Elias's coded note led the police to the cistern, and Elias's testimony and the unsent email to the journal confirmed the motive. His phone was found in her locker.
                """);
        publish(c);
    }

    // =====================================================================================
    // helpers
    // =====================================================================================
    private User createUser(String username, String email, String password, Role role) {
        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(encoder.encode(password));
        u.setRole(role);
        return users.save(u);
    }

    private MysteryCase newCase(User creator, String title, String description, Category category, Difficulty difficulty,
                                int minutes, String location, String date, String cover, String story, String background,
                                String objectives) {
        MysteryCase c = new MysteryCase();
        c.setCreator(creator);
        c.setTitle(title);
        c.setDescription(description);
        c.setCategory(category);
        c.setDifficulty(difficulty);
        c.setEstimatedDuration(minutes);
        c.setLocation(location);
        c.setIncidentDate(date);
        c.setCoverImage(cover);
        c.setStory(story.strip());
        c.setBackground(background.strip());
        c.setObjectives(objectives.strip());
        c.setStatus(CaseStatus.DRAFT);
        return cases.save(c);
    }

    private void publish(MysteryCase c) {
        c.setStatus(CaseStatus.PUBLISHED);
        cases.save(c);
    }

    private Suspect suspect(MysteryCase c, String name, int age, String occupation, String relationship,
                            String description, String motive, String alibi) {
        Suspect s = new Suspect();
        s.setMysteryCase(c);
        s.setName(name);
        s.setAge(age);
        s.setOccupation(occupation);
        s.setRelationship(relationship);
        s.setDescription(description);
        s.setMotive(motive);
        s.setAlibi(alibi);
        return suspects.save(s);
    }

    private Evidence evidence(MysteryCase c, Suspect suspect, String title, EvidenceType type, boolean initial, String content) {
        Evidence e = new Evidence();
        e.setMysteryCase(c);
        e.setSuspect(suspect);
        e.setTitle(title);
        e.setType(type);
        e.setInitial(initial);
        e.setContent(content);
        return evidence.save(e);
    }

    private void puzzle(MysteryCase c, int order, PuzzleType type, String title, String description, String instructions,
                        String puzzleData, String answer, int points, Evidence unlocks, boolean isFinal,
                        String hint1, String hint2, String hint3) {
        Puzzle p = new Puzzle();
        p.setMysteryCase(c);
        p.setOrderNumber(order);
        p.setPuzzleType(type);
        p.setTitle(title);
        p.setDescription(description);
        p.setInstructions(instructions);
        p.setPuzzleData(puzzleData);
        p.setCorrectAnswer(answer);
        p.setPoints(points);
        p.setUnlockedEvidence(unlocks);
        p.setFinalPuzzle(isFinal);
        p = puzzles.save(p);
        hint(p, 1, hint1, 10);
        hint(p, 2, hint2, 20);
        hint(p, 3, hint3, 30);
    }

    private void hint(Puzzle p, int level, String content, int cost) {
        Hint h = new Hint();
        h.setPuzzle(p);
        h.setHintLevel(level);
        h.setHintContent(content);
        h.setPointsCost(cost);
        hints.save(h);
    }

    private void solution(MysteryCase c, Suspect culprit, String motive, String explanation) {
        CaseSolution s = new CaseSolution();
        s.setMysteryCase(c);
        s.setCulprit(culprit);
        s.setTrueMotive(motive);
        s.setFullExplanation(explanation.strip());
        solutions.save(s);
    }

    /** Builds {"key":["a","b"]} - the public JSON used by the puzzle interface. */
    private static String data(String key, String... values) {
        StringBuilder sb = new StringBuilder("{\"" + key + "\":[");
        for (int i = 0; i < values.length; i++) {
            if (i > 0) sb.append(',');
            sb.append('"').append(escape(values[i])).append('"');
        }
        return sb.append("]}").toString();
    }

    /** Builds {"key":"value"}. */
    private static String text(String key, String value) {
        return "{\"" + key + "\":\"" + escape(value) + "\"}";
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
