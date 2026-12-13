package com.example.domain

object TheoryCurriculum {

    val lessons: List<TheoryLesson> = listOf(
        TheoryLesson(
            id = "lesson_01_fundamentals",
            orderNumber = 1,
            title = "Cybersecurity Fundamentals",
            subtitle = "CIA Triad, threats, risk & ethical defense",
            difficulty = DifficultyLevel.BEGINNER,
            estimatedMinutes = 8,
            summary = "Cybersecurity protects systems, networks, and data from unauthorized access, disruption, or theft using the CIA Triad as its foundation.",
            sections = listOf(
                LessonSection(
                    heading = "The CIA Triad",
                    body = "Confidentiality ensures only authorized people can read sensitive data (e.g., encryption). Integrity guarantees data is not altered unexpectedly (e.g., cryptographic hashes). Availability ensures authorized users can reliably access systems when needed (e.g., backups and DDoS protection)."
                ),
                LessonSection(
                    heading = "Threat, Vulnerability & Risk",
                    body = "A vulnerability is a weakness in code or configuration. A threat is any actor or event capable of exploiting that weakness. Risk is the likelihood and business impact if the threat exploits the vulnerability."
                ),
                LessonSection(
                    heading = "Ethical Guidelines",
                    body = "Defensive security professionals only test or audit systems with explicit written authorization. Always practice in isolated labs rather than real external targets."
                )
            ),
            examples = listOf(
                "Encrypting patient health records protects Confidentiality.",
                "Verifying a software download with SHA-256 protects Integrity.",
                "Running redundant servers across zones protects Availability."
            ),
            terminology = listOf(
                GlossaryTerm("Confidentiality", "Restricting information access to authorized identities only."),
                GlossaryTerm("Integrity", "Ensuring data remains accurate and untampered."),
                GlossaryTerm("Availability", "Keeping systems operational and accessible for legitimate users."),
                GlossaryTerm("Attack Surface", "All entry points where an unauthorized user could attempt access.")
            ),
            knowledgeCheck = QuizQuestion(
                id = "kc_01",
                prompt = "Which pillar of the CIA Triad is violated when an attacker modifies a bank transfer amount in transit?",
                format = QuestionFormat.MULTIPLE_CHOICE,
                options = listOf("Availability", "Integrity", "Portability", "Scalability"),
                correctIndex = 1,
                explanation = "Unauthorized modification of data violates Integrity."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_01_1",
                    prompt = "Keeping a database encrypted so leaked backups cannot be read primarily enforces:",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf("Confidentiality", "Availability", "Non-repudiation", "Load balancing"),
                    correctIndex = 0,
                    explanation = "Encryption hides plaintext from unauthorized viewers, upholding Confidentiality."
                ),
                QuizQuestion(
                    id = "q_01_2",
                    prompt = "True or False: Testing a company's public website for vulnerabilities without permission is acceptable if you do not steal data.",
                    format = QuestionFormat.TRUE_FALSE,
                    options = listOf("True", "False"),
                    correctIndex = 1,
                    explanation = "False. Security testing without explicit authorization is illegal and unethical."
                ),
                QuizQuestion(
                    id = "q_01_3",
                    prompt = "An unpatched server bug that could allow unauthorized access is called a:",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf("Vulnerability", "Checksum", "Firewall rule", "Backup"),
                    correctIndex = 0,
                    explanation = "A weakness in a system or application is a vulnerability."
                )
            )
        ),
        TheoryLesson(
            id = "lesson_02_networking",
            orderNumber = 2,
            title = "Networking Fundamentals",
            subtitle = "OSI layers, TCP vs UDP, and common ports",
            difficulty = DifficultyLevel.BEGINNER,
            estimatedMinutes = 10,
            summary = "Understanding how packets travel across networks helps defenders spot suspicious traffic and lock down exposed services.",
            sections = listOf(
                LessonSection(
                    heading = "How Data Travels (TCP/IP & OSI)",
                    body = "Network communication is organized into layers: Physical/Link (MAC addresses, Ethernet), Network (IP routing), Transport (TCP reliable streams vs UDP fast datagrams), and Application (HTTP, DNS, SSH)."
                ),
                LessonSection(
                    heading = "TCP vs UDP",
                    body = "TCP uses a three-way handshake (SYN, SYN-ACK, ACK) to guarantee delivery and ordering—ideal for HTTPS and SSH. UDP sends packets without handshakes—ideal for DNS lookups and streaming."
                ),
                LessonSection(
                    heading = "Well-Known Ports",
                    body = "Ports identify services on a host: 22 (SSH), 53 (DNS), 80 (HTTP), 443 (HTTPS), 3306 (MySQL), 5432 (PostgreSQL). Closing unused ports dramatically reduces exposure."
                )
            ),
            examples = listOf(
                "Port 443 serves encrypted HTTPS traffic while Port 80 serves unencrypted HTTP.",
                "SSH on Port 22 replaces insecure plaintext Telnet on Port 23."
            ),
            terminology = listOf(
                GlossaryTerm("TCP Handshake", "SYN -> SYN-ACK -> ACK sequence establishing a reliable session."),
                GlossaryTerm("Port", "A 16-bit number (0-65535) routing traffic to a specific network service."),
                GlossaryTerm("Packet", "A formatted unit of data carried over a packet-switched network.")
            ),
            knowledgeCheck = QuizQuestion(
                id = "kc_02",
                prompt = "Which sequence correctly represents a TCP three-way handshake?",
                format = QuestionFormat.MULTIPLE_CHOICE,
                options = listOf("ACK -> SYN -> FIN", "SYN -> SYN-ACK -> ACK", "GET -> POST -> OK", "HELLO -> KEY -> DATA"),
                correctIndex = 1,
                explanation = "TCP begins with SYN from client, SYN-ACK from server, and ACK from client."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_02_1",
                    prompt = "Which protocol provides encrypted remote terminal administration on port 22?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf("Telnet", "FTP", "SSH", "HTTP"),
                    correctIndex = 2,
                    explanation = "SSH (Secure Shell) encrypts remote administrative sessions on port 22."
                ),
                QuizQuestion(
                    id = "q_02_2",
                    prompt = "True or False: UDP performs a three-way handshake before sending application data.",
                    format = QuestionFormat.TRUE_FALSE,
                    options = listOf("True", "False"),
                    correctIndex = 1,
                    explanation = "False. UDP is connectionless and skips the TCP handshake."
                ),
                QuizQuestion(
                    id = "q_02_3",
                    prompt = "Why should plaintext protocols like Telnet (23) and FTP (21) be disabled on modern networks?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf(
                        "They send credentials and data unencrypted",
                        "They use too much battery",
                        "They only work on IPv6",
                        "They block HTTPS traffic"
                    ),
                    correctIndex = 0,
                    explanation = "Anyone sniffing the network can read Telnet and FTP passwords in cleartext."
                )
            )
        ),
        TheoryLesson(
            id = "lesson_03_ip_dns",
            orderNumber = 3,
            title = "IP Addresses and DNS",
            subtitle = "IPv4/IPv6, private ranges, subnets & DNS records",
            difficulty = DifficultyLevel.BEGINNER,
            estimatedMinutes = 9,
            summary = "IP addressing routes packets to devices, while DNS translates human-readable domain names into IP addresses.",
            sections = listOf(
                LessonSection(
                    heading = "Public vs Private IPv4 (RFC 1918)",
                    body = "Private IP ranges (10.0.0.0/8, 172.16.0.0/12, 192.168.0.0/16) are used inside internal LANs and cannot be routed directly on the public internet without NAT."
                ),
                LessonSection(
                    heading = "CIDR Notation",
                    body = "A CIDR suffix like 192.168.1.0/24 specifies that the first 24 bits identify the network and the remaining 8 bits identify hosts (254 usable host addresses)."
                ),
                LessonSection(
                    heading = "DNS Record Types",
                    body = "A records map domains to IPv4 addresses, AAAA to IPv6, MX to mail servers, CNAME to aliases, and TXT records hold verification/security policies like SPF and DMARC."
                )
            ),
            examples = listOf(
                "10.20.5.12 is a private internal IP; 93.184.216.34 is a public routable IP.",
                "An SPF TXT record ('v=spf1 -all') prevents attackers from spoofing domain emails."
            ),
            terminology = listOf(
                GlossaryTerm("DNS", "Domain Name System; translates hostnames into IP addresses."),
                GlossaryTerm("CIDR", "Classless Inter-Domain Routing, e.g., /24 subnet mask."),
                GlossaryTerm("SPF", "Sender Policy Framework TXT record authorizing mail senders.")
            ),
            knowledgeCheck = QuizQuestion(
                id = "kc_03",
                prompt = "Which IPv4 address belongs to a private RFC 1918 network?",
                format = QuestionFormat.MULTIPLE_CHOICE,
                options = listOf("8.8.8.8", "172.20.14.5", "1.1.1.1", "198.51.100.2"),
                correctIndex = 1,
                explanation = "172.16.0.0/12 (172.16.0.0 to 172.31.255.255) is reserved for private networks."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_03_1",
                    prompt = "Which DNS record maps a domain name to an IPv4 address?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf("MX", "A", "TXT", "PTR"),
                    correctIndex = 1,
                    explanation = "An A (Address) record maps a hostname to a 32-bit IPv4 address."
                ),
                QuizQuestion(
                    id = "q_03_2",
                    prompt = "True or False: 192.168.10.5 is directly routable over the public internet without NAT.",
                    format = QuestionFormat.TRUE_FALSE,
                    options = listOf("True", "False"),
                    correctIndex = 1,
                    explanation = "False. 192.168.0.0/16 is a private range dropped by public internet routers."
                ),
                QuizQuestion(
                    id = "q_03_3",
                    prompt = "Which DNS record type commonly stores email anti-spoofing policies like SPF?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf("TXT", "AAAA", "SRV", "NS"),
                    correctIndex = 0,
                    explanation = "TXT records store human/machine-readable policies including SPF and DMARC."
                )
            )
        ),
        TheoryLesson(
            id = "lesson_04_linux",
            orderNumber = 4,
            title = "Linux Fundamentals",
            subtitle = "Filesystem, permissions, logs & CLI essentials",
            difficulty = DifficultyLevel.BEGINNER,
            estimatedMinutes = 10,
            summary = "Most cloud servers, containers, and security appliances run on Linux. Mastering navigation and file permissions is vital for defense.",
            sections = listOf(
                LessonSection(
                    heading = "Key Directories",
                    body = "/etc holds system configuration files, /var/log stores system and authentication logs, /home contains user directories, and /tmp holds temporary files."
                ),
                LessonSection(
                    heading = "File Permissions (rwx)",
                    body = "Linux permissions divide access into Owner, Group, and Others using Read (4), Write (2), and Execute (1). Mode 600 (rw-------) restricts a private key to its owner only."
                ),
                LessonSection(
                    heading = "Inspecting Logs & Processes",
                    body = "Commands like ls, pwd, cat, grep, and ps let defenders inspect directories, search logs for failed logins, and review running processes without altering system state."
                )
            ),
            examples = listOf(
                "chmod 600 id_ed25519 ensures no other user can read your SSH private key.",
                "grep 'Failed password' /var/log/auth.log reveals brute-force login attempts."
            ),
            terminology = listOf(
                GlossaryTerm("chmod", "Command to change file access permissions."),
                GlossaryTerm("grep", "Utility for searching text patterns inside files."),
                GlossaryTerm("Least Privilege", "Granting users only the minimum permissions required.")
            ),
            knowledgeCheck = QuizQuestion(
                id = "kc_04",
                prompt = "What does numeric permission 600 mean on a sensitive config file?",
                format = QuestionFormat.MULTIPLE_CHOICE,
                options = listOf(
                    "Everyone can read and write",
                    "Owner can read/write; group and others have no access",
                    "Everyone can execute the file",
                    "Only root can delete it"
                ),
                correctIndex = 1,
                explanation = "6 = 4(read)+2(write) for owner, 0 for group, 0 for others."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_04_1",
                    prompt = "Where are Linux authentication and system logs typically stored?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf("/var/log", "/usr/bin", "/dev/null", "/boot"),
                    correctIndex = 0,
                    explanation = "/var/log is the standard directory for system, kernel, and auth logs."
                ),
                QuizQuestion(
                    id = "q_04_2",
                    prompt = "True or False: Setting world-writable permissions (777) on web application files is a safe practice.",
                    format = QuestionFormat.TRUE_FALSE,
                    options = listOf("True", "False"),
                    correctIndex = 1,
                    explanation = "False. Mode 777 allows any local user or compromised service to modify or execute the files."
                ),
                QuizQuestion(
                    id = "q_04_3",
                    prompt = "Which command prints your current working directory in Linux?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf("cd", "pwd", "ls", "whoami"),
                    correctIndex = 1,
                    explanation = "pwd stands for Print Working Directory."
                )
            )
        ),
        TheoryLesson(
            id = "lesson_05_os_security",
            orderNumber = 5,
            title = "Operating System Security",
            subtitle = "Hardening, least privilege, patching & services",
            difficulty = DifficultyLevel.INTERMEDIATE,
            estimatedMinutes = 9,
            summary = "Operating system hardening minimizes the attack surface by disabling unnecessary services, enforcing least privilege, and applying timely updates.",
            sections = listOf(
                LessonSection(
                    heading = "Principle of Least Privilege",
                    body = "Daily work should run under standard non-admin accounts. Administrative elevation (sudo/UAC) should be used only for specific tasks and audited."
                ),
                LessonSection(
                    heading = "Patch Management & Service Hardening",
                    body = "Unpatched OS kernels and background daemons are common entry points. Remove unused packages, enable host firewalls, and enforce disk encryption."
                ),
                LessonSection(
                    heading = "Sandboxing & Mandatory Access Control",
                    body = "Modern OSes like Android use per-app UID sandboxes, SELinux policies, and scoped permissions so one compromised app cannot read another app's private storage."
                )
            ),
            examples = listOf(
                "Disabling direct root SSH login and requiring non-root sudo reduces brute-force impact.",
                "Android isolates each app with its own Linux UID and SELinux context."
            ),
            terminology = listOf(
                GlossaryTerm("Hardening", "Securing a system by reducing vulnerabilities and attack surface."),
                GlossaryTerm("Sandboxing", "Isolating processes so untrusted code cannot access host resources."),
                GlossaryTerm("Privilege Escalation", "Gaining higher system permissions than intended.")
            ),
            knowledgeCheck = QuizQuestion(
                id = "kc_05",
                prompt = "Why does running everyday applications as a standard user instead of Administrator/root improve security?",
                format = QuestionFormat.MULTIPLE_CHOICE,
                options = listOf(
                    "It limits the damage malicious code can do to system files",
                    "It makes Wi-Fi speeds faster",
                    "It disables all firewalls automatically",
                    "It eliminates the need for passwords"
                ),
                correctIndex = 0,
                explanation = "Without admin privileges, compromised apps cannot modify OS binaries or global settings."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_05_1",
                    prompt = "Which security control isolates mobile apps so one app cannot read another app's private database?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf("Application Sandboxing", "Port Forwarding", "DNS Caching", "Split Tunneling"),
                    correctIndex = 0,
                    explanation = "OS sandboxing assigns isolated storage and permissions per app."
                ),
                QuizQuestion(
                    id = "q_05_2",
                    prompt = "True or False: Turning off OS security updates prevents new bugs from affecting your device.",
                    format = QuestionFormat.TRUE_FALSE,
                    options = listOf("True", "False"),
                    correctIndex = 1,
                    explanation = "False. Security updates patch known vulnerabilities actively targeted by attackers."
                ),
                QuizQuestion(
                    id = "q_05_3",
                    prompt = "What is the primary goal of OS hardening?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf(
                        "Reducing the system's attack surface",
                        "Installing extra games and services",
                        "Sharing admin credentials across teams",
                        "Opening all firewall ports"
                    ),
                    correctIndex = 0,
                    explanation = "Hardening strips away unnecessary services, permissions, and weak defaults."
                )
            )
        ),
        TheoryLesson(
            id = "lesson_06_web_security",
            orderNumber = 6,
            title = "Web Security Concepts",
            subtitle = "HTTPS, session cookies, SQLi, XSS & OWASP basics",
            difficulty = DifficultyLevel.INTERMEDIATE,
            estimatedMinutes = 11,
            summary = "Web applications face untrusted input from across the globe. Safe coding separates user data from code and protects session tokens.",
            sections = listOf(
                LessonSection(
                    heading = "Transport & Cookie Security",
                    body = "HTTPS encrypts requests and responses with TLS. Session cookies should set HttpOnly (blocking JavaScript access), Secure (HTTPS-only), and SameSite flags."
                ),
                LessonSection(
                    heading = "Injection & Cross-Site Scripting (XSS)",
                    body = "SQL Injection occurs when raw user input is concatenated into SQL queries; parameterized queries prevent it. XSS happens when untrusted input renders as executable HTML/JS; output encoding and CSP prevent it."
                ),
                LessonSection(
                    heading = "Broken Access Control",
                    body = "Always enforce authorization checks on the server for every request—never trust client-side UI hiding or user-supplied IDs without ownership verification."
                )
            ),
            examples = listOf(
                "Using PreparedStatement('SELECT * FROM users WHERE id = ?') neutralizes SQL injection.",
                "Adding Content-Security-Policy restricts where scripts can load and run."
            ),
            terminology = listOf(
                GlossaryTerm("Parameterized Query", "SQL statement separating query structure from bound data values."),
                GlossaryTerm("HttpOnly Cookie", "Cookie inaccessible to client-side document.cookie scripts."),
                GlossaryTerm("CSP", "Content Security Policy header mitigating XSS execution.")
            ),
            knowledgeCheck = QuizQuestion(
                id = "kc_06",
                prompt = "Which cookie attribute prevents client-side JavaScript from reading a session cookie?",
                format = QuestionFormat.MULTIPLE_CHOICE,
                options = listOf("Max-Age", "HttpOnly", "Domain", "Path"),
                correctIndex = 1,
                explanation = "HttpOnly blocks document.cookie access, reducing session theft risk during XSS."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_06_1",
                    prompt = "What is the most effective primary defense against SQL Injection?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf(
                        "Parameterized queries / prepared statements",
                        "Hiding the login form with CSS",
                        "Using GET instead of POST",
                        "Disabling HTTPS"
                    ),
                    correctIndex = 0,
                    explanation = "Parameterized queries ensure user input is treated strictly as data, never executable SQL."
                ),
                QuizQuestion(
                    id = "q_06_2",
                    prompt = "True or False: Client-side JavaScript validation alone is sufficient to secure a web API.",
                    format = QuestionFormat.TRUE_FALSE,
                    options = listOf("True", "False"),
                    correctIndex = 1,
                    explanation = "False. Attackers can bypass browser JavaScript entirely using curl or HTTP proxies."
                ),
                QuizQuestion(
                    id = "q_06_3",
                    prompt = "Which HTTP security header helps mitigate clickjacking attacks by blocking iframe embedding?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf("X-Frame-Options", "Accept-Language", "Cache-Control", "ETag"),
                    correctIndex = 0,
                    explanation = "X-Frame-Options: DENY or SAMEORIGIN prevents malicious framing."
                )
            )
        ),
        TheoryLesson(
            id = "lesson_07_password_security",
            orderNumber = 7,
            title = "Password Security",
            subtitle = "Entropy, salting, Argon2/bcrypt & MFA",
            difficulty = DifficultyLevel.BEGINNER,
            estimatedMinutes = 8,
            summary = "Strong authentication combines long unique passphrases, slow salted password hashing on servers, and multi-factor authentication.",
            sections = listOf(
                LessonSection(
                    heading = "Length Beats Complexity Tricks",
                    body = "Replacing 'a' with '@' in a short word is easily guessed by cracking rules. A 16+ character random passphrase has far higher mathematical entropy."
                ),
                LessonSection(
                    heading = "Salted Adaptive Hashing",
                    body = "Servers must never store plaintext passwords or fast unsalted hashes like MD5/SHA-1. Use unique random salts with slow memory-hard algorithms like Argon2id or bcrypt."
                ),
                LessonSection(
                    heading = "Multi-Factor Authentication (MFA)",
                    body = "Passwords alone can be phished or leaked. App-based TOTP codes or hardware FIDO2 passkeys block unauthorized logins even if a password is stolen."
                )
            ),
            examples = listOf(
                "'correct-horse-battery-nebula-94' is far stronger than 'P@ssw0rd1'.",
                "Salting guarantees two users with identical passwords produce completely different database hashes."
            ),
            terminology = listOf(
                GlossaryTerm("Entropy", "Measure of unpredictability and search-space size in bits."),
                GlossaryTerm("Salt", "Unique random data added to each password before hashing."),
                GlossaryTerm("Credential Stuffing", "Reusing leaked passwords from one breach against other sites.")
            ),
            knowledgeCheck = QuizQuestion(
                id = "kc_07",
                prompt = "Why do servers add a unique random 'salt' to each user's password before hashing?",
                format = QuestionFormat.MULTIPLE_CHOICE,
                options = listOf(
                    "To defeat precomputed rainbow tables and hide identical passwords",
                    "To make passwords shorter in memory",
                    "To allow admins to decrypt user passwords",
                    "To speed up network transmission"
                ),
                correctIndex = 0,
                explanation = "Unique salts ensure every hash is distinct, defeating precomputed lookup tables."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_07_1",
                    prompt = "Which algorithm is specifically designed for secure server-side password storage?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf("Argon2id", "Base64", "MD5", "ROT13"),
                    correctIndex = 0,
                    explanation = "Argon2id is memory-hard and intentionally slow to resist GPU cracking."
                ),
                QuizQuestion(
                    id = "q_07_2",
                    prompt = "True or False: Base64 encoding a password keeps it safe in a database.",
                    format = QuestionFormat.TRUE_FALSE,
                    options = listOf("True", "False"),
                    correctIndex = 1,
                    explanation = "False. Base64 is reversible encoding, not cryptographic hashing or encryption."
                ),
                QuizQuestion(
                    id = "q_07_3",
                    prompt = "What risk does reusing the same password across multiple websites create?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf(
                        "Credential stuffing if any one site suffers a breach",
                        "Higher CPU usage on the phone",
                        "Automatic DNS expiration",
                        "Loss of TLS certificates"
                    ),
                    correctIndex = 0,
                    explanation = "If one service leaks credentials, attackers automate logins across other sites."
                )
            )
        ),
        TheoryLesson(
            id = "lesson_08_cryptography",
            orderNumber = 8,
            title = "Cryptography Fundamentals",
            subtitle = "Symmetric AES, asymmetric keys, hashing & TLS",
            difficulty = DifficultyLevel.INTERMEDIATE,
            estimatedMinutes = 11,
            summary = "Cryptography provides confidentiality, integrity, and authenticity using mathematically hard problems—never rely on secret custom algorithms.",
            sections = listOf(
                LessonSection(
                    heading = "Encryption vs Encoding vs Hashing",
                    body = "Encoding (Base64, Hex) transforms format for transport with NO secrecy. Hashing (SHA-256) is one-way to verify integrity. Encryption (AES-GCM) is two-way using a secret key."
                ),
                LessonSection(
                    heading = "Symmetric vs Asymmetric",
                    body = "Symmetric encryption (AES-256) uses the same key to encrypt and decrypt—fast for bulk data. Asymmetric cryptography (RSA, ECC/Ed25519) uses a public/private key pair for key exchange and digital signatures."
                ),
                LessonSection(
                    heading = "Digital Signatures & TLS",
                    body = "Signing a hash with a private key proves authenticity and integrity. TLS combines asymmetric certificates to verify the server and agree on a fast symmetric session key."
                )
            ),
            examples = listOf(
                "Changing 1 character in input completely changes its SHA-256 digest (Avalanche Effect).",
                "TLS 1.3 encrypts web traffic using authenticated symmetric ciphers like AES-GCM or ChaCha20."
            ),
            terminology = listOf(
                GlossaryTerm("Symmetric Encryption", "Shared single key used for both encryption and decryption."),
                GlossaryTerm("Asymmetric Key Pair", "Mathematically linked public key and private key."),
                GlossaryTerm("Avalanche Effect", "Small input change produces a drastically different hash output.")
            ),
            knowledgeCheck = QuizQuestion(
                id = "kc_08",
                prompt = "Which cryptographic operation is one-way and used to verify file integrity?",
                format = QuestionFormat.MULTIPLE_CHOICE,
                options = listOf("SHA-256 Hashing", "Base64 Encoding", "AES Encryption", "URL Encoding"),
                correctIndex = 0,
                explanation = "Cryptographic hash functions like SHA-256 cannot be reversed to recover input data."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_08_1",
                    prompt = "In asymmetric cryptography, which key should NEVER be shared with anyone?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf("Private Key", "Public Key", "Certificate Serial", "Domain Name"),
                    correctIndex = 0,
                    explanation = "The private key must stay secret; anyone with the public key can verify signatures or encrypt to it."
                ),
                QuizQuestion(
                    id = "q_08_2",
                    prompt = "True or False: AES-256 is an asymmetric public-key encryption algorithm.",
                    format = QuestionFormat.TRUE_FALSE,
                    options = listOf("True", "False"),
                    correctIndex = 1,
                    explanation = "False. AES is a symmetric block cipher using a shared secret key."
                ),
                QuizQuestion(
                    id = "q_08_3",
                    prompt = "What property ensures a tiny typo in a file yields a completely unrelated SHA-256 hash?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf("Avalanche effect", "Key rotation", "Port knocking", "Compression"),
                    correctIndex = 0,
                    explanation = "The avalanche effect causes a single bit flip to alter roughly half of the output hash bits."
                )
            )
        ),
        TheoryLesson(
            id = "lesson_09_vuln_management",
            orderNumber = 9,
            title = "Vulnerability Management",
            subtitle = "CVEs, CVSS scoring, asset inventory & remediation",
            difficulty = DifficultyLevel.ADVANCED,
            estimatedMinutes = 9,
            summary = "Vulnerability management is the continuous cycle of discovering assets, scanning for weaknesses, prioritizing by real risk, and verifying fixes.",
            sections = listOf(
                LessonSection(
                    heading = "CVE & CVSS Basics",
                    body = "Common Vulnerabilities and Exposures (CVE) assigns unique IDs like CVE-2024-XXXX to public flaws. CVSS scores severity from 0.0 to 10.0 based on attack vector, complexity, and impact."
                ),
                LessonSection(
                    heading = "Risk-Based Prioritization",
                    body = "You cannot patch everything at once. Prioritize critical CVSS scores on internet-facing systems or vulnerabilities with known active exploitation (CISA KEV)."
                ),
                LessonSection(
                    heading = "Verification & Regression Prevention",
                    body = "After patching or applying compensating controls (like WAF rules), re-scan to confirm remediation and add automated dependency checks in CI/CD."
                )
            ),
            examples = listOf(
                "A CVSS 9.8 remote code execution bug on an external login server takes priority over a CVSS 4.2 local bug on an isolated test box.",
                "Software Bill of Materials (SBOM) tracks third-party library versions across apps."
            ),
            terminology = listOf(
                GlossaryTerm("CVE", "Common Vulnerabilities and Exposures public identifier."),
                GlossaryTerm("CVSS", "Common Vulnerability Scoring System (0-10 severity scale)."),
                GlossaryTerm("Compensating Control", "Temporary safeguard reducing risk until a patch is applied.")
            ),
            knowledgeCheck = QuizQuestion(
                id = "kc_09",
                prompt = "Two flaws both have CVSS 8.5. One is on an internet-facing API, the other on an offline air-gapped lab. Which should be patched first?",
                format = QuestionFormat.MULTIPLE_CHOICE,
                options = listOf(
                    "The internet-facing API due to higher exposure",
                    "The offline lab machine first",
                    "Neither requires remediation",
                    "Whichever has the longer CVE number"
                ),
                correctIndex = 0,
                explanation = "Real risk combines severity with exposure and exploitability."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_09_1",
                    prompt = "What is the very first step before a team can effectively manage vulnerabilities?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf(
                        "Asset discovery and inventory",
                        "Deleting old log files",
                        "Disabling alerts",
                        "Changing monitor brightness"
                    ),
                    correctIndex = 0,
                    explanation = "You cannot protect or patch servers and libraries you do not know exist."
                ),
                QuizQuestion(
                    id = "q_09_2",
                    prompt = "True or False: Applying a firewall rule to block an exposed vulnerable port while waiting for a vendor patch is a compensating control.",
                    format = QuestionFormat.TRUE_FALSE,
                    options = listOf("True", "False"),
                    correctIndex = 0,
                    explanation = "True. Compensating controls lower immediate risk until permanent patching completes."
                ),
                QuizQuestion(
                    id = "q_09_3",
                    prompt = "What scale does CVSS use to score vulnerability severity?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf("0.0 to 10.0", "1 to 5 stars", "0 to 1024", "A to F"),
                    correctIndex = 0,
                    explanation = "CVSS rates severity on a 0.0 to 10.0 numerical scale (Low, Medium, High, Critical)."
                )
            )
        ),
        TheoryLesson(
            id = "lesson_10_incident_response",
            orderNumber = 10,
            title = "Defensive Security & Incident Response",
            subtitle = "PICERL lifecycle, SIEM detection, containment & recovery",
            difficulty = DifficultyLevel.ADVANCED,
            estimatedMinutes = 11,
            summary = "When a security incident happens, disciplined preparation and rapid containment prevent small compromises from becoming catastrophic breaches.",
            sections = listOf(
                LessonSection(
                    heading = "The PICERL Lifecycle",
                    body = "1) Preparation (playbooks, backups, logging), 2) Identification (triaging alerts), 3) Containment (isolating affected hosts without wiping volatile evidence), 4) Eradication (removing persistence/malware), 5) Recovery (clean restoration & monitoring), 6) Lessons Learned."
                ),
                LessonSection(
                    heading = "SIEM & Log Correlation",
                    body = "A SIEM centralizes firewall, auth, and application logs so analysts can spot patterns—like 40 failed logins followed by a sudden success from an unusual country."
                ),
                LessonSection(
                    heading = "Evidence Preservation",
                    body = "Before rebooting or reimaging a compromised system, preserve logs and compute SHA-256 hashes of forensic artifacts so root cause can be proven."
                )
            ),
            examples = listOf(
                "Disconnecting an infected workstation from the network (VLAN isolation) contains lateral movement while keeping memory intact.",
                "Rotating compromised API tokens is part of Eradication."
            ),
            terminology = listOf(
                GlossaryTerm("Containment", "Stopping an active incident from spreading further."),
                GlossaryTerm("SIEM", "Security Information and Event Management log correlation platform."),
                GlossaryTerm("IOC", "Indicator of Compromise such as a malicious IP or file hash.")
            ),
            knowledgeCheck = QuizQuestion(
                id = "kc_10",
                prompt = "Why should a responder isolate a compromised host from the network BEFORE wiping its disk?",
                format = QuestionFormat.MULTIPLE_CHOICE,
                options = listOf(
                    "To stop lateral spread while preserving forensic evidence for root-cause analysis",
                    "To let the malware finish encrypting",
                    "To avoid writing an incident report",
                    "To reset the router firmware"
                ),
                correctIndex = 0,
                explanation = "Immediate wiping destroys evidence of how the attacker got in; isolation stops spread safely."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_10_1",
                    prompt = "In the PICERL incident response framework, what comes directly after Identification?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf("Containment", "Preparation", "Archiving", "Marketing"),
                    correctIndex = 0,
                    explanation = "PICERL: Preparation, Identification, Containment, Eradication, Recovery, Lessons Learned."
                ),
                QuizQuestion(
                    id = "q_10_2",
                    prompt = "True or False: Keeping offline, tested backups is part of both Preparation and Recovery.",
                    format = QuestionFormat.TRUE_FALSE,
                    options = listOf("True", "False"),
                    correctIndex = 0,
                    explanation = "True. You prepare backups beforehand so you can recover cleanly after an incident."
                ),
                QuizQuestion(
                    id = "q_10_3",
                    prompt = "Which action belongs to the Eradication phase after an account compromise?",
                    format = QuestionFormat.MULTIPLE_CHOICE,
                    options = listOf(
                        "Revoking stolen session tokens and removing unauthorized SSH keys",
                        "Ignoring the alert until Monday",
                        "Publishing user passwords",
                        "Disabling audit logging"
                    ),
                    correctIndex = 0,
                    explanation = "Eradication removes all attacker access mechanisms and persistence."
                )
            )
        )
    )

    fun getLessonById(id: String): TheoryLesson? = lessons.firstOrNull { it.id == id }
}
