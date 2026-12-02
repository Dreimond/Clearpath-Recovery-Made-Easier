package com.example.data.repository

import com.example.data.model.FirstMeetingFaq
import com.example.data.model.LiteratureItem
import com.example.data.model.RecoveryArticle
import com.example.data.model.RecoveryResource
import com.example.data.model.RecoveryStep
import com.example.data.model.ResourceCategory

object ResourcesCatalog {

    val immediateHelplines: List<RecoveryResource> = listOf(
        RecoveryResource(
            id = "samhsa_helpline",
            title = "SAMHSA National Helpline",
            subtitle = "Alcohol & Drug Substance Use Treatment Referral",
            description = "Free, confidential, 24/7 information and treatment referral service in English and Spanish for individuals and families facing alcohol or drug use disorders. TTY: 1-800-487-4889.",
            category = ResourceCategory.IMMEDIATE_HELP,
            phoneDisplay = "1-800-662-4357",
            phoneDial = "18006624357",
            websiteUrl = "https://www.samhsa.gov/find-help/national-helpline",
            availability = "24/7 • Free & Confidential • English & Spanish",
            isUrgent = true
        ),
        RecoveryResource(
            id = "lifeline_988",
            title = "988 Suicide & Crisis Lifeline",
            subtitle = "Emotional Distress & Crisis Counseling",
            description = "Speak or text immediately with a trained crisis counselor if you are feeling overwhelmed, in emotional distress, or worried about a loved one.",
            category = ResourceCategory.IMMEDIATE_HELP,
            phoneDisplay = "988",
            phoneDial = "988",
            smsNumber = "988",
            smsBody = "",
            websiteUrl = "https://988lifeline.org/",
            availability = "24/7 • Call or Text • Free & Confidential",
            isUrgent = true
        ),
        RecoveryResource(
            id = "crisis_text_line",
            title = "Crisis Text Line",
            subtitle = "24/7 Free Crisis Support via Text",
            description = "Prefer texting over calling? Text HOME to 741741 to connect privately with a volunteer crisis counselor.",
            category = ResourceCategory.IMMEDIATE_HELP,
            smsNumber = "741741",
            smsBody = "HOME",
            websiteUrl = "https://www.crisistextline.org/",
            availability = "24/7 • Text HOME to 741741 • Free",
            isUrgent = true
        ),
        RecoveryResource(
            id = "never_use_alone",
            title = "Never Use Alone",
            subtitle = "24/7 Confidential Overdose Prevention Line",
            description = "Peer-run, judgment-free 24/7 phone line where a trained operator stays on the line with you and alerts EMS only if you become unresponsive.",
            category = ResourceCategory.IMMEDIATE_HELP,
            phoneDisplay = "1-800-484-3731",
            phoneDial = "18004843731",
            websiteUrl = "https://neverusealone.com/",
            availability = "24/7 • Confidential • Harm Reduction",
            isUrgent = true
        )
    )

    val allResources: List<RecoveryResource> = immediateHelplines + listOf(
        RecoveryResource(
            id = "na_official",
            title = "Narcotics Anonymous (NA.org)",
            subtitle = "Official N.A. World Services & Meeting Search",
            description = "Find local Narcotics Anonymous meetings, regional phone lines, official Basic Text & Informational Pamphlets, and recovery support worldwide.",
            category = ResourceCategory.MUTUAL_SUPPORT,
            websiteUrl = "https://www.na.org/meetingsearch/",
            availability = "Global N.A. Directory • Free Fellowship"
        ),
        RecoveryResource(
            id = "virtual_na",
            title = "Virtual N.A. (24/7 Online Meetings)",
            subtitle = "Worldwide Video & Phone N.A. Meetings",
            description = "Join Narcotics Anonymous meetings online or by phone at any hour of the day or night across time zones and languages.",
            category = ResourceCategory.MUTUAL_SUPPORT,
            websiteUrl = "https://virtual-na.org/",
            availability = "24/7 Live N.A. Meetings • Worldwide"
        ),
        RecoveryResource(
            id = "aa_official",
            title = "Alcoholics Anonymous (AA.org)",
            subtitle = "Official A.A. Fellowship & Local Offices",
            description = "Find local A.A. central offices, intergroups, official literature including the Big Book, and regional meeting directories worldwide.",
            category = ResourceCategory.MUTUAL_SUPPORT,
            websiteUrl = "https://www.aa.org/find-aa",
            availability = "Global A.A. Directory • Free Fellowship"
        ),
        RecoveryResource(
            id = "oiaa_online",
            title = "Online Intergroup of A.A.",
            subtitle = "24/7 Virtual Video & Phone A.A. Meetings",
            description = "Join live A.A. meetings around the clock from anywhere in the world via video, phone, or chat, in dozens of languages.",
            category = ResourceCategory.MUTUAL_SUPPORT,
            websiteUrl = "https://aa-intergroup.org/meetings/",
            availability = "24/7 Live A.A. Meetings • Worldwide"
        ),
        RecoveryResource(
            id = "nar_anon",
            title = "Nar-Anon Family Groups",
            subtitle = "Support for Families & Friends Affected by Addiction",
            description = "A worldwide 12-Step fellowship for relatives and friends whose lives have been affected by someone else's drug addiction.",
            category = ResourceCategory.FAMILY_FRIENDS,
            phoneDisplay = "1-800-477-6291",
            phoneDial = "18004776291",
            websiteUrl = "https://www.nar-anon.org/",
            availability = "Worldwide Family Groups • Free"
        ),
        RecoveryResource(
            id = "al_anon",
            title = "Al-Anon & Alateen Family Groups",
            subtitle = "Support for Families & Friends Affected by Drinking",
            description = "A welcoming fellowship for partners, parents, friends, and teens whose lives have been affected by someone else's drinking.",
            category = ResourceCategory.FAMILY_FRIENDS,
            phoneDisplay = "1-888-425-2666",
            phoneDial = "18884252666",
            websiteUrl = "https://al-anon.org/",
            availability = "Meeting Info Line • Worldwide Groups"
        ),
        RecoveryResource(
            id = "find_treatment",
            title = "FindTreatment.gov",
            subtitle = "SAMHSA Confidential Treatment Locator",
            description = "Search state-licensed detox centers, inpatient rehab, outpatient clinics, and medication-assisted treatment (MAT) programs by ZIP code and sliding-scale cost.",
            category = ResourceCategory.TREATMENT,
            phoneDisplay = "1-800-662-4357",
            phoneDial = "18006624357",
            websiteUrl = "https://findtreatment.gov/",
            availability = "U.S. Nationwide • Confidential Search"
        ),
        RecoveryResource(
            id = "niaaa_navigator",
            title = "NIAAA Alcohol Treatment Navigator",
            subtitle = "National Institutes of Health (NIH) Guide",
            description = "Evidence-based toolkit from the National Institute on Alcohol Abuse and Alcoholism to evaluate treatment quality, telehealth doctors, and FDA-approved medications.",
            category = ResourceCategory.TREATMENT,
            websiteUrl = "https://alcoholtreatment.niaaa.nih.gov/",
            availability = "NIH Resource • Evidence-Based"
        ),
        RecoveryResource(
            id = "smart_recovery",
            title = "SMART Recovery",
            subtitle = "Secular, Science-Based Mutual Support",
            description = "Self-empowering peer support meetings grounded in Cognitive Behavioral Therapy (CBT) and motivational tools for alcohol, drugs, and addictive behaviors.",
            category = ResourceCategory.MUTUAL_SUPPORT,
            websiteUrl = "https://www.smartrecovery.org/",
            availability = "In-Person & Online Meetings • Free"
        ),
        RecoveryResource(
            id = "poison_control",
            title = "America's Poison Centers",
            subtitle = "24/7 Medical Toxicology Guidance",
            description = "Free, confidential 24/7 expert medical guidance regarding acute alcohol or substance interactions. Call 911 immediately if someone is unconscious, seizing, or breathing slowly.",
            category = ResourceCategory.MEDICAL_INFO,
            phoneDisplay = "1-800-222-1222",
            phoneDial = "18002221222",
            websiteUrl = "https://poisoncenters.org/",
            availability = "24/7 • Free & Confidential"
        )
    )

    val newcomerFaqs: List<FirstMeetingFaq> = listOf(
        FirstMeetingFaq(
            id = "faq_speak",
            question = "Do I have to speak or introduce myself?",
            answer = "No. In both A.A. and N.A., you are completely welcome to simply sit and listen. If someone goes around the room, you can say 'Hi, I'm just here to listen today' or 'I pass.' Nobody will pressure you to talk."
        ),
        FirstMeetingFaq(
            id = "faq_aa_vs_na",
            question = "Should I attend A.A., N.A., or both?",
            answer = "Alcoholics Anonymous focuses primarily on recovery from alcohol, while Narcotics Anonymous welcomes recovery from addiction to any substance (including alcohol). Many people attend whichever fellowship feels most welcoming—or attend both."
        ),
        FirstMeetingFaq(
            id = "faq_open_closed",
            question = "What is the difference between Open and Closed meetings?",
            answer = "Open meetings welcome everyone—whether you are questioning your drinking or drug use, supporting a loved one, or simply curious. Closed meetings are reserved for people who have a desire to stop drinking or using."
        ),
        FirstMeetingFaq(
            id = "faq_cost",
            question = "Does it cost anything to attend?",
            answer = "There are no dues or fees for A.A. or N.A. membership. Groups pass a voluntary basket to cover rent and coffee, and newcomers are never expected to contribute."
        ),
        FirstMeetingFaq(
            id = "faq_anonymous",
            question = "Is my privacy really protected?",
            answer = "Yes. Most people use only their first name, no attendance lists are kept for newcomers, and members share a strong commitment that who you see and what you hear stays in the room."
        ),
        FirstMeetingFaq(
            id = "faq_online",
            question = "Can I keep my camera off in an online meeting?",
            answer = "Many online A.A. and N.A. meetings let you listen with your camera off and microphone muted, though some groups briefly ask participants to check in on video to prevent disruptions. Check the meeting notes before joining."
        ),
        FirstMeetingFaq(
            id = "faq_fit",
            question = "What if the first meeting doesn't feel like the right fit?",
            answer = "Every recovery group has its own personality—some are quiet and reflective, others are energetic, secular, or focused on newcomers. Trying three or four different groups helps you find a community where you feel comfortable."
        )
    )

    val twelveSteps: List<RecoveryStep> = listOf(
        RecoveryStep(1, "We admitted we were powerless over our addiction / alcohol—that our lives had become unmanageable."),
        RecoveryStep(2, "Came to believe that a Power greater than ourselves could restore us to sanity."),
        RecoveryStep(3, "Made a decision to turn our will and our lives over to the care of God as we understood Him."),
        RecoveryStep(4, "Made a searching and fearless moral inventory of ourselves."),
        RecoveryStep(5, "Admitted to God, to ourselves, and to another human being the exact nature of our wrongs."),
        RecoveryStep(6, "Were entirely ready to have God remove all these defects of character."),
        RecoveryStep(7, "Humbly asked Him to remove our shortcomings."),
        RecoveryStep(8, "Made a list of all persons we had harmed, and became willing to make amends to them all."),
        RecoveryStep(9, "Made direct amends to such people wherever possible, except when to do so would injure them or others."),
        RecoveryStep(10, "Continued to take personal inventory and when we were wrong promptly admitted it."),
        RecoveryStep(11, "Sought through prayer and meditation to improve our conscious contact with God as we understood Him, praying only for knowledge of His will for us and the power to carry that out."),
        RecoveryStep(12, "Having had a spiritual awakening as the result of these Steps, we tried to carry this message to others in need, and to practice these principles in all our affairs.")
    )

    const val SERENITY_PRAYER =
        "Grant me the serenity to accept the things I cannot change, courage to change the things I can, and wisdom to know the difference."

    val naLiterature: List<LiteratureItem> = listOf(
        LiteratureItem(
            id = "na_lit_basic_text",
            title = "Narcotics Anonymous (Basic Text)",
            authorOrSource = "N.A. World Services",
            summary = "The foundational recovery book of Narcotics Anonymous, covering who is an addict, how the program works, and real stories of recovery.",
            url = "https://www.na.org/?ID=ips-eng-index",
            tag = "N.A. Core Text"
        ),
        LiteratureItem(
            id = "na_lit_jft",
            title = "Just for Today — Daily Meditation",
            authorOrSource = "N.A. World Services",
            summary = "Read today's official Narcotics Anonymous daily meditation—a short reflection focused on staying clean one day at a time.",
            url = "https://www.jftna.org/jft/",
            tag = "N.A. Daily Reading"
        ),
        LiteratureItem(
            id = "na_lit_ip1",
            title = "IP #1: Who, What, How, and Why",
            authorOrSource = "N.A. Informational Pamphlet",
            summary = "An essential introduction read at most N.A. meetings explaining what Narcotics Anonymous is and how recovery begins.",
            url = "https://www.na.org/admin/include/spaw2/uploads/pdf/litfiles/us_english/IP/EN3101.pdf",
            tag = "N.A. Newcomers"
        ),
        LiteratureItem(
            id = "na_lit_ip7",
            title = "IP #7: Am I an Addict?",
            authorOrSource = "N.A. Informational Pamphlet",
            summary = "A private, non-judgmental set of self-reflection questions to help you evaluate your relationship with drugs and alcohol.",
            url = "https://www.na.org/admin/include/spaw2/uploads/pdf/litfiles/us_english/IP/EN3107.pdf",
            tag = "N.A. Self-Check"
        ),
        LiteratureItem(
            id = "na_lit_ip11",
            title = "IP #11: Sponsorship",
            authorOrSource = "N.A. Informational Pamphlet",
            summary = "Practical guidance on what an N.A. sponsor does, how to ask someone to be your sponsor, and how to build trust in recovery.",
            url = "https://www.na.org/admin/include/spaw2/uploads/pdf/litfiles/us_english/IP/EN3111.pdf",
            tag = "N.A. Support"
        ),
        LiteratureItem(
            id = "na_lit_welcome",
            title = "IP #22: Welcome to Narcotics Anonymous",
            authorOrSource = "N.A. Informational Pamphlet",
            summary = "Warm, plain-language reassurance for anyone walking into their very first N.A. meeting.",
            url = "https://www.na.org/admin/include/spaw2/uploads/pdf/litfiles/us_english/IP/EN3122.pdf",
            tag = "N.A. Newcomers"
        )
    )

    val aaLiterature: List<LiteratureItem> = listOf(
        LiteratureItem(
            id = "lit_big_book",
            title = "Alcoholics Anonymous (The Big Book)",
            authorOrSource = "A.A. World Services",
            summary = "The foundational text of Alcoholics Anonymous, describing the Twelve Step recovery program and personal stories of sobriety.",
            url = "https://www.aa.org/the-big-book",
            tag = "A.A. Core Text"
        ),
        LiteratureItem(
            id = "lit_12x12",
            title = "Twelve Steps and Twelve Traditions",
            authorOrSource = "A.A. World Services",
            summary = "In-depth essays exploring each of the Twelve Steps for individual recovery and the Twelve Traditions that guide A.A. groups.",
            url = "https://www.aa.org/twelve-steps-twelve-traditions",
            tag = "A.A. Step Study"
        ),
        LiteratureItem(
            id = "lit_living_sober",
            title = "Living Sober",
            authorOrSource = "A.A. World Services",
            summary = "Practical, day-to-day strategies shared by A.A. members for navigating urges, social events, stress, and early sobriety.",
            url = "https://www.aa.org/living-sober-book",
            tag = "A.A. Practical Guide"
        ),
        LiteratureItem(
            id = "lit_daily_reflections",
            title = "Daily Reflections",
            authorOrSource = "A.A. World Services",
            summary = "A short meditation and recovery reflection for every calendar day of the year, written by and for A.A. members.",
            url = "https://www.aa.org/daily-reflections",
            tag = "A.A. Daily Reading"
        ),
        LiteratureItem(
            id = "lit_is_aa_for_you",
            title = "Is A.A. For You? (12 Questions)",
            authorOrSource = "A.A. Official Pamphlet",
            summary = "A private, pressure-free 12-question self-assessment to help you decide whether Alcoholics Anonymous may be helpful.",
            url = "https://www.aa.org/self-assessment",
            tag = "A.A. Self-Check"
        ),
        LiteratureItem(
            id = "lit_newcomer_asks",
            title = "A Newcomer Asks",
            authorOrSource = "A.A. Official Pamphlet",
            summary = "Clear, friendly answers to the most common questions people have before attending their first A.A. meeting.",
            url = "https://www.aa.org/newcomer-asks",
            tag = "A.A. Newcomers"
        )
    )

    val recoveryArticles: List<RecoveryArticle> = listOf(
        RecoveryArticle(
            id = "art_nida_addiction",
            title = "Understanding Drug Use and Addiction",
            source = "NIDA / National Institutes of Health",
            readTime = "6 min read",
            summary = "Clear, science-based explanation of how substance addiction affects brain pathways, why recovery takes support, and proven paths forward.",
            url = "https://nida.nih.gov/publications/drugfacts/understanding-drug-use-addiction",
            topic = "Drug Recovery"
        ),
        RecoveryArticle(
            id = "art_naloxone_safety",
            title = "Opioid Overdose Reversal with Naloxone (Narcan)",
            source = "NIDA / NIH",
            readTime = "4 min read",
            summary = "How to recognize signs of an opioid overdose, administer life-saving naloxone safely, and where to access free overdose reversal kits.",
            url = "https://nida.nih.gov/publications/drugfacts/naloxone",
            topic = "Harm Reduction"
        ),
        RecoveryArticle(
            id = "art_aud",
            title = "Understanding Alcohol Use Disorder",
            source = "NIAAA / National Institutes of Health",
            readTime = "6 min read",
            summary = "Learn how alcohol affects the brain, signs of mild to severe alcohol use disorder, and why evidence-based recovery works.",
            url = "https://www.niaaa.nih.gov/publications/brochures-and-fact-sheets/understanding-alcohol-use-disorder",
            topic = "Alcohol Recovery"
        ),
        RecoveryArticle(
            id = "art_treatment_options",
            title = "Treatment for Substance & Alcohol Use: Finding Help",
            source = "NIAAA & SAMHSA / NIH",
            readTime = "8 min read",
            summary = "Overview of behavioral therapies, FDA-approved medications (MAT), mutual-support fellowships, and how to compare care options.",
            url = "https://www.niaaa.nih.gov/publications/brochures-and-fact-sheets/treatment-alcohol-problems-finding-and-getting-help",
            topic = "Treatment Guide"
        ),
        RecoveryArticle(
            id = "art_withdrawal_safety",
            title = "Withdrawal Safety: Symptoms & When to Seek Medical Care",
            source = "MedlinePlus / U.S. National Library of Medicine",
            readTime = "4 min read",
            summary = "Essential medical guidance on recognizing mild versus dangerous alcohol, benzodiazepine, or opioid withdrawal symptoms and planning detox safely.",
            url = "https://medlineplus.gov/ency/article/000764.htm",
            topic = "Medical Safety"
        ),
        RecoveryArticle(
            id = "art_families",
            title = "Resources for Families Coping with Substance Use",
            source = "SAMHSA",
            readTime = "6 min read",
            summary = "Compassionate advice for partners, parents, and friends on setting healthy boundaries and supporting a loved one in recovery.",
            url = "https://www.samhsa.gov/families",
            topic = "Family Support"
        ),
        RecoveryArticle(
            id = "art_urges_toolbox",
            title = "Managing Cravings, Triggers, and Urges",
            source = "SMART Recovery Toolbox",
            readTime = "5 min read",
            summary = "Cognitive behavioral exercises such as urge surfing, cost-benefit analysis, and grounding techniques for tough moments.",
            url = "https://smartrecovery.org/toolbox",
            topic = "Craving Tools"
        )
    )
}
