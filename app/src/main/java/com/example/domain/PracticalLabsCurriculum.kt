package com.example.domain

object PracticalLabsCurriculum {

    val labs: List<PracticalLab> = listOf(
        PracticalLab(
            id = "lab_01_linux",
            orderNumber = 1,
            title = "Linux Command Simulator",
            subtitle = "Navigate filesystems, inspect logs & permissions safely",
            difficulty = DifficultyLevel.BEGINNER,
            engineType = LabEngineType.LINUX_TERMINAL,
            introduction = "Practice essential Linux defensive commands inside an isolated virtual shell with mock system files and auth logs.",
            learningObjective = "Navigate directories, locate hidden configuration files, and inspect authentication logs using grep.",
            instructions = listOf(
                "Type 'help' or tap quick command chips to inspect the simulated filesystem.",
                "Solve each of the 3 guided tasks below the terminal prompt.",
                "Commands are strictly sandboxed to fictional files—no host OS commands are executed."
            ),
            hints = listOf(
                "Use 'ls -la' to reveal hidden dotfiles starting with a dot.",
                "Use 'cd Logs' then 'grep FAILED auth.log' to inspect failed login alerts."
            )
        ),
        PracticalLab(
            id = "lab_02_networking",
            orderNumber = 2,
            title = "Networking Simulator",
            subtitle = "Inspect topology, open ports & insecure services",
            difficulty = DifficultyLevel.BEGINNER,
            engineType = LabEngineType.NETWORK_SCANNER,
            introduction = "Examine an isolated fictional corporate subnet (10.0.1.0/24) to discover running services and flag insecure cleartext ports.",
            learningObjective = "Identify open ports on simulated hosts and distinguish encrypted services from legacy plaintext protocols.",
            instructions = listOf(
                "Select a host in the simulated 10.0.1.0/24 topology.",
                "Run simulated port inspection or ping diagnostics.",
                "Answer the security audit questions to complete the lab."
            ),
            hints = listOf(
                "Port 23 (Telnet) and Port 21 (FTP) transmit credentials without encryption.",
                "HTTPS runs on TCP Port 443 and SSH runs on TCP Port 22."
            )
        ),
        PracticalLab(
            id = "lab_03_ip_dns",
            orderNumber = 3,
            title = "IP & DNS Learning Simulator",
            subtitle = "Resolve DNS records & classify private/public IPs",
            difficulty = DifficultyLevel.BEGINNER,
            engineType = LabEngineType.IP_DNS_SIMULATOR,
            introduction = "Query a simulated internal DNS resolver for A, MX, and TXT records and classify IPv4 subnets accurately.",
            learningObjective = "Interpret DNS records (including SPF TXT anti-spoofing policies) and distinguish RFC 1918 private IPs from public IPs.",
            instructions = listOf(
                "Enter or select a fictional domain (e.g. nexus-bank.internal) and record type.",
                "Inspect the returned DNS response and TTL.",
                "Complete the 3 subnet and DNS security checks."
            ),
            hints = listOf(
                "Private IPv4 ranges are 10.0.0.0/8, 172.16.0.0/12, and 192.168.0.0/16.",
                "Look for 'v=spf1' inside TXT records to verify mail sender authorization."
            )
        ),
        PracticalLab(
            id = "lab_04_password",
            orderNumber = 4,
            title = "Password Strength Analyzer",
            subtitle = "Measure entropy, patterns & crack resistance locally",
            difficulty = DifficultyLevel.BEGINNER,
            engineType = LabEngineType.PASSWORD_ANALYZER,
            introduction = "Test sample passwords locally on-device to see how length, character diversity, and predictable patterns affect entropy. Never enter your real personal passwords.",
            learningObjective = "Understand bit entropy and build a high-entropy passphrase that resists dictionary and brute-force attacks.",
            instructions = listOf(
                "Test the sample presets or type a fictional test passphrase.",
                "Observe the live entropy bits, pattern warnings, and simulated crack estimate.",
                "Craft a test passphrase reaching >= 70 bits of entropy with zero pattern warnings to pass."
            ),
            hints = listOf(
                "A 4-word diceware passphrase (e.g. 'silver-cedar-orbit-quartz-92') easily beats short complex strings.",
                "Avoid keyboard walks like 'qwerty' or common years like '2024'."
            )
        ),
        PracticalLab(
            id = "lab_05_crypto",
            orderNumber = 5,
            title = "Cryptography Playground",
            subtitle = "SHA-256 hashing, Base64 encoding & Caesar cipher",
            difficulty = DifficultyLevel.BEGINNER,
            engineType = LabEngineType.CRYPTO_PLAYGROUND,
            introduction = "Experiment with real local SHA-256 hashing, reversible Base64 encoding, and classical Caesar shifts to see how encoding differs from cryptographic hashing.",
            learningObjective = "Demonstrate the SHA-256 avalanche effect and decode encoded telemetry strings.",
            instructions = listOf(
                "Switch between SHA-256, Base64, and Caesar tools.",
                "Modify a single character in SHA-256 mode to observe the avalanche effect.",
                "Solve the 2 cryptography verification exercises."
            ),
            hints = listOf(
                "Base64 strings often end with '=' or '==' padding.",
                "SHA-256 always outputs 64 hexadecimal characters (256 bits) regardless of input length."
            )
        ),
        PracticalLab(
            id = "lab_06_sqli",
            orderNumber = 6,
            title = "SQL Injection Prevention Lab",
            subtitle = "Compare unsafe concatenation vs prepared statements",
            difficulty = DifficultyLevel.INTERMEDIATE,
            engineType = LabEngineType.SQL_INJECTION_DEFENSE,
            introduction = "Inspect a simulated login backend and observe how unsafe string concatenation alters SQL logic—then switch to parameterized queries to neutralize it.",
            learningObjective = "Recognize why raw SQL string concatenation fails and implement safe parameterized bindings.",
            instructions = listOf(
                "Test benign and malicious sample inputs against the simulated Unsafe SQL mode.",
                "Watch how the parsed SQL AST changes when quotes alter query structure.",
                "Enable Parameterized Query defense and fix the vulnerable Kotlin/SQL code snippet."
            ),
            hints = listOf(
                "Notice how \"' OR '1'='1\" turns the WHERE clause into an always-true condition in string concatenation.",
                "Using '?' placeholders binds user text strictly as a literal parameter."
            )
        ),
        PracticalLab(
            id = "lab_07_xss",
            orderNumber = 7,
            title = "XSS Prevention Simulator",
            subtitle = "Test HTML escaping & Content Security Policy",
            difficulty = DifficultyLevel.INTERMEDIATE,
            engineType = LabEngineType.XSS_DEFENSE,
            introduction = "Simulate a web comment previewer to understand how unescaped HTML/script tags trigger Cross-Site Scripting and how output encoding stops it.",
            learningObjective = "Apply context-aware HTML entity encoding and strict CSP directives to prevent script execution.",
            instructions = listOf(
                "Select a sample XSS payload to see what happens in Unsafe Raw HTML mode.",
                "Toggle HTML Entity Encoding and Content-Security-Policy (CSP) defenses.",
                "Confirm the neutralized output renders safely as inert text."
            ),
            hints = listOf(
                "Converting '<' to '&lt;' and '>' to '&gt;' prevents the browser from parsing tags.",
                "script-src 'self' blocks inline and external untrusted scripts."
            )
        ),
        PracticalLab(
            id = "lab_08_secure_coding",
            orderNumber = 8,
            title = "Secure Coding Laboratory",
            subtitle = "Audit code snippets & select defensive patches",
            difficulty = DifficultyLevel.INTERMEDIATE,
            engineType = LabEngineType.SECURE_CODING_LAB,
            introduction = "Review 4 realistic Android/backend code snippets containing common security flaws and select the secure remediation.",
            learningObjective = "Spot hardcoded secrets, weak hashes, path traversal, and insecure randomness during code review.",
            instructions = listOf(
                "Read each code snippet carefully.",
                "Identify the security flaw and choose the secure replacement code.",
                "Review the defensive explanation after each submission."
            ),
            hints = listOf(
                "Tokens or secrets should come from secure BuildConfig/environment vaults, never string literals.",
                "Always use SecureRandom instead of java.util.Random for security tokens."
            )
        ),
        PracticalLab(
            id = "lab_09_log_analysis",
            orderNumber = 9,
            title = "Log Analysis Laboratory",
            subtitle = "Investigate SIEM logs for brute-force & anomaly IOCs",
            difficulty = DifficultyLevel.INTERMEDIATE,
            engineType = LabEngineType.LOG_ANALYSIS_LAB,
            introduction = "Filter and search simulated server authentication and nginx logs to pinpoint an attacker IP and compromised endpoint.",
            learningObjective = "Correlate log timestamps, HTTP status codes, and failed login bursts to detect intrusion attempts.",
            instructions = listOf(
                "Use the severity filter (ALL / WARN / ALERT) and keyword search box.",
                "Identify which external IP triggered repeated 401/Failed password alerts.",
                "Submit your forensic findings."
            ),
            hints = listOf(
                "Filter by 'ALERT' or search 'Failed' to spot the brute-force source IP.",
                "Check which IP finally received a 200 OK or 'Accepted' after failures."
            )
        ),
        PracticalLab(
            id = "lab_10_firewall",
            orderNumber = 10,
            title = "Firewall Configuration Simulator",
            subtitle = "Author ALLOW/DENY rules & test live simulated packets",
            difficulty = DifficultyLevel.INTERMEDIATE,
            engineType = LabEngineType.FIREWALL_CONFIG,
            introduction = "Configure an edge firewall rule table so legitimate HTTPS users and VPN admins can connect while blocking exposed SSH and SMB probes.",
            learningObjective = "Apply least-privilege ingress firewall rules ordered from specific allow rules to default deny.",
            instructions = listOf(
                "Toggle or update the rules for Ports 443 (HTTPS), 22 (SSH), and 445 (SMB).",
                "Tap 'Run Traffic Test' to simulate 4 packets hitting your firewall.",
                "Achieve 4/4 safe packet decisions to pass the lab."
            ),
            hints = listOf(
                "Allow TCP 443 from Any (0.0.0.0/0), restrict TCP 22 to Admin VPN (10.8.0.0/24), and DENY TCP 445 from Any."
            )
        ),
        PracticalLab(
            id = "lab_11_forensics",
            orderNumber = 11,
            title = "Digital Forensics Simulator",
            subtitle = "Verify SHA-256 chain of custody & magic bytes",
            difficulty = DifficultyLevel.ADVANCED,
            engineType = LabEngineType.DIGITAL_FORENSICS,
            introduction = "Inspect fictional incident artifacts using hex magic-byte headers and SHA-256 checksum comparison to spot disguised files and tampering.",
            learningObjective = "Detect file extension spoofing using magic bytes and verify forensic evidence integrity.",
            instructions = listOf(
                "Inspect the 3 seized artifact records and their hex header signatures.",
                "Compare each artifact's current SHA-256 against the acquisition baseline.",
                "Flag the spoofed executable and tampered evidence item."
            ),
            hints = listOf(
                "PDF files begin with '%PDF' (25 50 44 46). An ELF binary starts with '7F 45 4C 46' (.ELF).",
                "Any mismatch in SHA-256 indicates post-collection tampering."
            )
        ),
        PracticalLab(
            id = "lab_12_incident_response",
            orderNumber = 12,
            title = "Incident Response Simulator",
            subtitle = "Run a live PICERL ransomware containment drill",
            difficulty = DifficultyLevel.ADVANCED,
            engineType = LabEngineType.INCIDENT_RESPONSE,
            introduction = "Lead a simulated SOC response from initial phishing alert through network containment, token revocation, and verified recovery.",
            learningObjective = "Make accurate incident response decisions without destroying volatile forensic evidence or paying ransoms.",
            instructions = listOf(
                "Read each phase briefing carefully.",
                "Choose the optimal defensive action at each decision gate.",
                "Complete all 4 PICERL scenario stages."
            ),
            hints = listOf(
                "Always isolate an infected host from the network BEFORE wiping it.",
                "Rotate all potentially exposed credentials during Eradication."
            )
        ),
        PracticalLab(
            id = "lab_13_api_security",
            orderNumber = 13,
            title = "API Security Learning Lab",
            subtitle = "Audit JWT payloads, BOLA/IDOR & rate limiting",
            difficulty = DifficultyLevel.ADVANCED,
            engineType = LabEngineType.API_SECURITY,
            introduction = "Inspect mock REST API requests and decoded JWT claims to identify Broken Object Level Authorization (BOLA/IDOR) and insecure token configuration.",
            learningObjective = "Detect IDOR vulnerabilities, weak JWT algorithm settings, and missing rate limits in APIs.",
            instructions = listOf(
                "Inspect the mock HTTP request, JWT header/payload, and server response.",
                "Identify why user_101 was able to fetch user_102's invoice.",
                "Select the correct server-side authorization and rate-limiting fixes."
            ),
            hints = listOf(
                "BOLA/IDOR happens when the server checks authentication (valid JWT) but fails to check object ownership.",
                "Never accept 'alg: none' in JWT verification."
            )
        ),
        PracticalLab(
            id = "lab_14_web_headers",
            orderNumber = 14,
            title = "Web Security Practice Lab",
            subtitle = "Harden HTTP headers & cookies from Grade F to A+",
            difficulty = DifficultyLevel.INTERMEDIATE,
            engineType = LabEngineType.WEB_HEADERS_AUDIT,
            introduction = "Audit a fictional web server's HTTP response headers and enable missing defensive headers to reach an A+ security posture.",
            learningObjective = "Configure HSTS, CSP, X-Content-Type-Options, X-Frame-Options, and secure cookie flags properly.",
            instructions = listOf(
                "Inspect the current live HTTP response headers of 'portal.cybernex.local'.",
                "Enable and configure the missing security headers.",
                "Run the Security Audit scanner to verify Grade A+."
            ),
            hints = listOf(
                "Strict-Transport-Security forces browsers to use HTTPS only.",
                "X-Content-Type-Options: nosniff prevents MIME-type confusion attacks."
            )
        ),
        PracticalLab(
            id = "lab_15_ctf",
            orderNumber = 15,
            title = "Beginner-to-Advanced CTF Puzzles",
            subtitle = "Decode, investigate & capture CNX{...} flags",
            difficulty = DifficultyLevel.ADVANCED,
            engineType = LabEngineType.CTF_PUZZLES,
            introduction = "Put all your skills together in 5 isolated Capture-The-Flag puzzles ranging from Beginner decoding to Advanced log & cipher forensics.",
            learningObjective = "Apply Base64/Hex decoding, Caesar shifting, log correlation, and JWT inspection to recover CNX{...} flags.",
            instructions = listOf(
                "Select any CTF puzzle stage and inspect the artifact clue.",
                "Use the built-in helper scratchpad or hints if needed.",
                "Submit the exact flag format CNX{...} to score points."
            ),
            hints = listOf(
                "Flags always match the format CNX{UPPERCASE_WORDS}.",
                "Try decoding Stage 1 Base64 'Q05Ye0JBU0U2NF9ERUNPREV9'!"
            )
        )
    )

    fun getLabById(id: String): PracticalLab? = labs.firstOrNull { it.id == id }
}
