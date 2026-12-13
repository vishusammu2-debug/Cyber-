package com.example.domain

object ChallengesCurriculum {

    val challenges: List<CyberChallenge> = listOf(
        CyberChallenge(
            id = "ch_01",
            title = "Phishing URL Inspection",
            category = "Fundamentals",
            difficulty = DifficultyLevel.BEGINNER,
            format = QuestionFormat.SCENARIO,
            points = 100,
            scenarioContext = "An employee receives an urgent email linking to: https://login.paypa1-security-verify.com/auth",
            question = "What makes this URL suspicious?",
            options = listOf(
                "It uses HTTPS",
                "Lookalike domain typosquatting ('paypa1' with a digit 1) on an unrelated domain",
                "It contains '/auth' at the end",
                "The URL is lowercase"
            ),
            correctIndex = 1,
            explanation = "Attackers register lookalike domains (paypa1 instead of paypal) even with valid HTTPS certificates."
        ),
        CyberChallenge(
            id = "ch_02",
            title = "SSH vs Telnet Audit",
            category = "Networking",
            difficulty = DifficultyLevel.BEGINNER,
            format = QuestionFormat.TRUE_FALSE,
            points = 75,
            scenarioContext = "A legacy switch has TCP port 23 (Telnet) open on the corporate LAN.",
            question = "True or False: Telnet encrypts administrative passwords automatically when used inside a LAN.",
            options = listOf("True", "False"),
            correctIndex = 1,
            explanation = "False. Telnet transmits every keystroke—including root passwords—in plaintext."
        ),
        CyberChallenge(
            id = "ch_03",
            title = "Private Subnet Identification",
            category = "IP & DNS",
            difficulty = DifficultyLevel.BEGINNER,
            format = QuestionFormat.MULTIPLE_CHOICE,
            points = 100,
            scenarioContext = "You are reviewing firewall logs for internal vs external traffic.",
            question = "Which IP address represents an external public host rather than a private RFC 1918 host?",
            options = listOf("10.12.0.45", "192.168.4.18", "172.16.8.12", "203.0.113.42"),
            correctIndex = 3,
            explanation = "203.0.113.0/24 is outside the 10/8, 172.16/12, and 192.168/16 private ranges."
        ),
        CyberChallenge(
            id = "ch_04",
            title = "Linux Key Permissions",
            category = "Linux",
            difficulty = DifficultyLevel.BEGINNER,
            format = QuestionFormat.MULTIPLE_CHOICE,
            points = 100,
            scenarioContext = "OpenSSH refuses to use your key file ~/.ssh/id_ed25519 because permissions are 0644.",
            question = "Which chmod command sets the recommended owner-only read/write permissions?",
            options = listOf("chmod 777 id_ed25519", "chmod 600 id_ed25519", "chmod 444 id_ed25519", "chmod 755 id_ed25519"),
            correctIndex = 1,
            explanation = "chmod 600 restricts read/write strictly to the file owner."
        ),
        CyberChallenge(
            id = "ch_05",
            title = "Password Storage Policy",
            category = "Authentication",
            difficulty = DifficultyLevel.BEGINNER,
            format = QuestionFormat.MULTIPLE_CHOICE,
            points = 100,
            scenarioContext = "A startup team asks how to store user login passwords in PostgreSQL.",
            question = "Which approach meets modern security standards?",
            options = listOf(
                "Store Base64-encoded passwords",
                "Hash with unsalted MD5",
                "Hash with Argon2id using a unique random salt per user",
                "Encrypt all passwords with one hardcoded XOR key"
            ),
            correctIndex = 2,
            explanation = "Argon2id with unique per-user salts resists both rainbow tables and fast GPU brute-forcing."
        ),
        CyberChallenge(
            id = "ch_06",
            title = "SQL Injection Code Triage",
            category = "Web Security",
            difficulty = DifficultyLevel.INTERMEDIATE,
            format = QuestionFormat.SCENARIO,
            points = 150,
            scenarioContext = "Code review reveals: val sql = \"SELECT * FROM orders WHERE id = \" + userInput",
            question = "How should the developer fix this query safely?",
            options = listOf(
                "Replace '+' with string templates (\$userInput)",
                "Use a parameterized PreparedStatement with '?' placeholder",
                "Hide the query in a POST body",
                "Convert userInput to lowercase"
            ),
            correctIndex = 1,
            explanation = "Prepared statements bind input strictly as data values, preventing query structure manipulation."
        ),
        CyberChallenge(
            id = "ch_07",
            title = "Session Cookie Hardening",
            category = "Web Security",
            difficulty = DifficultyLevel.INTERMEDIATE,
            format = QuestionFormat.MULTIPLE_CHOICE,
            points = 150,
            scenarioContext = "A web portal sets an authentication cookie over HTTPS.",
            question = "Which combination of cookie flags provides the strongest defense against XSS theft and MITM sniffing?",
            options = listOf(
                "HttpOnly; Secure; SameSite=Lax",
                "Expires=Never; Public",
                "JavaScriptReadable; Domain=*",
                "No flags needed when using JSON"
            ),
            correctIndex = 0,
            explanation = "HttpOnly blocks JS access, Secure enforces HTTPS, and SameSite mitigates CSRF."
        ),
        CyberChallenge(
            id = "ch_08",
            title = "Network Topology Puzzle",
            category = "Networking",
            difficulty = DifficultyLevel.INTERMEDIATE,
            format = QuestionFormat.SCENARIO,
            points = 150,
            scenarioContext = "A database server (3306) only needs to talk to the internal Web App server (10.0.2.10), not the public internet.",
            question = "Which firewall rule is most secure for the Database tier?",
            options = listOf(
                "ALLOW TCP 3306 from 0.0.0.0/0",
                "ALLOW TCP 3306 from 10.0.2.10/32; DENY all other 3306 ingress",
                "ALLOW UDP 3306 from Any",
                "Disable the firewall and change port to 3307"
            ),
            correctIndex = 1,
            explanation = "Allowing only the exact internal app host IP follows least-privilege network segmentation."
        ),
        CyberChallenge(
            id = "ch_09",
            title = "Android Secret Hygiene",
            category = "Mobile Security",
            difficulty = DifficultyLevel.INTERMEDIATE,
            format = QuestionFormat.TRUE_FALSE,
            points = 125,
            scenarioContext = "A mobile developer stores a private admin API key inside a Kotlin `const val API_KEY` in the APK.",
            question = "True or False: Compiling the APK into bytecode hides hardcoded API keys from attackers.",
            options = listOf("True", "False"),
            correctIndex = 1,
            explanation = "False. Strings inside compiled APKs can be extracted easily using apktool or jadx."
        ),
        CyberChallenge(
            id = "ch_10",
            title = "SIEM Alert Correlation",
            category = "Log Analysis",
            difficulty = DifficultyLevel.INTERMEDIATE,
            format = QuestionFormat.SCENARIO,
            points = 150,
            scenarioContext = "Logs show 120 failed SSH logins from 198.51.100.77 in 20 seconds, followed by 1 successful login.",
            question = "What likely occurred and what is the immediate next step?",
            options = listOf(
                "Normal user typo; ignore the alert",
                "Brute-force compromise; block the IP, isolate the host, and rotate credentials",
                "DNS cache refresh; restart the browser",
                "Certificate renewal; delete auth.log"
            ),
            correctIndex = 1,
            explanation = "A burst of failures followed by success signals a successful credential attack requiring immediate containment."
        ),
        CyberChallenge(
            id = "ch_11",
            title = "BOLA / IDOR Authorization Flaw",
            category = "API Security",
            difficulty = DifficultyLevel.ADVANCED,
            format = QuestionFormat.SCENARIO,
            points = 200,
            scenarioContext = "GET /api/v1/invoices/9002 returns another customer's PDF invoice even though the caller only holds a valid JWT for user 104.",
            question = "Which vulnerability is this, and how is it fixed?",
            options = listOf(
                "Broken Object Level Authorization (IDOR); verify invoice.ownerId == currentUser.id on the server",
                "Weak TLS cipher; switch to HTTP",
                "CSS injection; sanitize fonts",
                "DNS spoofing; flush DNS cache"
            ),
            correctIndex = 0,
            explanation = "Valid authentication (JWT) is not authorization—servers must verify ownership of the requested resource ID."
        ),
        CyberChallenge(
            id = "ch_12",
            title = "Forensic Chain of Custody",
            category = "Digital Forensics",
            difficulty = DifficultyLevel.ADVANCED,
            format = QuestionFormat.SCENARIO,
            points = 200,
            scenarioContext = "An analyst captures a disk image from an incident server and records its SHA-256 hash before analysis.",
            question = "Why is computing SHA-256 on forensic evidence mandatory?",
            options = listOf(
                "To compress the disk image by 50%",
                "To mathematically prove the evidence was not altered during analysis or transfer",
                "To decrypt BitLocker volumes",
                "To speed up SSD reads"
            ),
            correctIndex = 1,
            explanation = "Matching SHA-256 digests before and after inspection proves integrity in chain of custody."
        ),
        CyberChallenge(
            id = "ch_13",
            title = "Ransomware Containment Decision",
            category = "Incident Response",
            difficulty = DifficultyLevel.ADVANCED,
            format = QuestionFormat.SCENARIO,
            points = 225,
            scenarioContext = "EDR flags suspicious file encryption activity on Host WS-14.",
            question = "What is the best immediate action?",
            options = listOf(
                "Format the workstation immediately",
                "Network-isolate WS-14 via EDR/switch while keeping volatile state for triage",
                "Email everyone in the company to open the attachment",
                "Shut down the backup server"
            ),
            correctIndex = 1,
            explanation = "Network isolation halts lateral spread and SMB encryption while preserving volatile forensic clues."
        ),
        CyberChallenge(
            id = "ch_14",
            title = "CVE Prioritization",
            category = "Vulnerability Mgmt",
            difficulty = DifficultyLevel.ADVANCED,
            format = QuestionFormat.SCENARIO,
            points = 200,
            scenarioContext = "Patch Tuesday drops 3 flaws: A) CVSS 9.8 RCE on public gateway, B) CVSS 7.1 local flaw on kiosk, C) CVSS 5.3 info leak on intranet.",
            question = "Which vulnerability should the security team remediate first?",
            options = listOf("Flaw A (CVSS 9.8 on public gateway)", "Flaw B", "Flaw C", "Patch all in alphabetical order"),
            correctIndex = 0,
            explanation = "Publicly exposed high-impact RCE flaws pose the highest immediate risk."
        ),
        CyberChallenge(
            id = "ch_15",
            title = "JWT Signature Trust",
            category = "API Security",
            difficulty = DifficultyLevel.ADVANCED,
            format = QuestionFormat.TRUE_FALSE,
            points = 175,
            scenarioContext = "An API reads the 'alg' field from an incoming JWT header without an allowlist, including 'alg: none'.",
            question = "True or False: Accepting 'alg: none' allows anyone to forge arbitrary JWT claims without a signing key.",
            options = listOf("True", "False"),
            correctIndex = 0,
            explanation = "True. Servers must explicitly enforce expected signing algorithms like RS256 or HS256 and reject 'none'."
        )
    )

    fun getDailyChallenge(dayIndex: Int): CyberChallenge {
        val safeIdx = (dayIndex % challenges.size).let { if (it < 0) 0 else it }
        return challenges[safeIdx]
    }

    fun getChallengeById(id: String): CyberChallenge? = challenges.firstOrNull { it.id == id }
}
