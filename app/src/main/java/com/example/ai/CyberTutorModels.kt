package com.example.ai

enum class TutorCategory(
    val displayName: String,
    val subtitle: String,
    val diagramNodes: List<String>
) {
    NETWORKING(
        displayName = "Networking",
        subtitle = "Packets, DNS, Firewalls & Ports",
        diagramNodes = listOf("Client", "DNS Lookup", "Firewall", "Server")
    ),
    LINUX(
        displayName = "Linux",
        subtitle = "Shell Commands, Logs & Permissions",
        diagramNodes = listOf("User", "Bash Shell", "Permissions", "Kernel Logs")
    ),
    ETHICAL_CYBERSECURITY(
        displayName = "Ethical Cybersecurity",
        subtitle = "Defensive Posture & Responsible Ethics",
        diagramNodes = listOf("Scope", "Audit", "Defense", "Report")
    ),
    WEB_SECURITY(
        displayName = "Web Security",
        subtitle = "SQLi Defense, XSS, CSP & Headers",
        diagramNodes = listOf("Browser", "HTTPS / CSP", "Prepared API", "Safe DB")
    ),
    CRYPTOGRAPHY(
        displayName = "Cryptography",
        subtitle = "AES, RSA, Hashing & TLS",
        diagramNodes = listOf("Plaintext", "Key / Salt", "Cipher / Hash", "Verified")
    ),
    DIGITAL_FORENSICS(
        displayName = "Digital Forensics",
        subtitle = "Artifacts, Timelines & Integrity",
        diagramNodes = listOf("Disk / Log", "SHA-256 Hash", "Timeline", "Evidence")
    ),
    SECURE_CODING(
        displayName = "Secure Coding",
        subtitle = "Input Validation & Safe APIs",
        diagramNodes = listOf("Input", "Validate", "Encode", "Safe Output")
    ),
    INCIDENT_RESPONSE(
        displayName = "Incident Response",
        subtitle = "Triage, Containment & Recovery",
        diagramNodes = listOf("Detect", "Contain", "Eradicate", "Recover")
    )
}

enum class TutorMode(
    val displayName: String,
    val instructionHint: String
) {
    PERSONAL_TEACHER(
        displayName = "Personal Teacher",
        instructionHint = "Teach warmly step-by-step like a dedicated private teacher using friendly everyday analogies."
    ),
    CLASSROOM(
        displayName = "Classroom",
        instructionHint = "Present like an interactive classroom whiteboard lecture with numbered concepts and a quick check."
    ),
    QUESTION(
        displayName = "Question",
        instructionHint = "Directly answer the student's question clearly without making them feel embarrassed."
    ),
    PRACTICE(
        displayName = "Practice",
        instructionHint = "Give a safe hands-on defensive exercise or lab hint guiding the student without giving raw attack steps."
    ),
    REVISION(
        displayName = "Revision",
        instructionHint = "Summarize into ultra-clear, memorable revision points and key terms for fast recall."
    ),
    EXAM_PREP(
        displayName = "Exam Prep",
        instructionHint = "Ask 1 short defensive practice question or explain common exam traps clearly."
    )
}
