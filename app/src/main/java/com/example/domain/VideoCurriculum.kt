package com.example.domain

import com.example.ai.TutorCategory

data class VideoChapter(
    val id: String,
    val title: String,
    val startMs: Long,
    val timestampLabel: String,
    val durationLabel: String,
    val keyPoints: List<String>,
    val scriptSummary: String
)

data class VideoLesson(
    val id: String,
    val orderNumber: Int,
    val title: String,
    val subtitle: String,
    val difficulty: DifficultyLevel,
    val tutorCategory: TutorCategory,
    val estimatedMinutes: Int,
    val licenseLabel: String,
    val defaultStreamUrl: String? = null,
    val defaultCaptionsUrl: String? = null,
    val chapters: List<VideoChapter>,
    val definitions: List<GlossaryTerm>,
    val examples: List<String>,
    val quiz: List<QuizQuestion>
)

data class AdminVideoMetadata(
    val videoId: String,
    val streamUrl: String?,
    val captionsUrl: String? = null,
    val licenseLabel: String = "Authorized Educational Video",
    val isActive: Boolean = true
)

object VideoCurriculumCatalog {

    val videos: List<VideoLesson> = listOf(
        VideoLesson(
            id = "vid_01",
            orderNumber = 1,
            title = "Computer & Networking Fundamentals",
            subtitle = "How hardware, OS processes, packets, and switches move data safely",
            difficulty = DifficultyLevel.BEGINNER,
            tutorCategory = TutorCategory.NETWORKING,
            estimatedMinutes = 8,
            licenseLabel = "CYBER GUARD Original Curriculum",
            chapters = listOf(
                VideoChapter(
                    id = "v1_c1",
                    title = "Clients, Servers & Packets",
                    startMs = 0L,
                    timestampLabel = "00:00",
                    durationLabel = "02:30",
                    keyPoints = listOf(
                        "Requests split into small packets with source and destination headers.",
                        "Switches forward frames on a local LAN; routers connect separate networks."
                    ),
                    scriptSummary = "Computers communicate by breaking messages into packets containing headers and payload. Local switches forward frames by MAC address, while routers inspect IP addresses to reach external networks."
                ),
                VideoChapter(
                    id = "v1_c2",
                    title = "OSI & TCP/IP Layers for Defenders",
                    startMs = 150_000L,
                    timestampLabel = "02:30",
                    durationLabel = "03:00",
                    keyPoints = listOf(
                        "Application layer protocols include HTTPS and DNS.",
                        "Transport layer ensures reliable ordered delivery with TCP."
                    ),
                    scriptSummary = "Understanding TCP/IP layers lets defenders spot where an issue occurs: link layer ARP spoofing vs transport TCP SYN floods vs application-layer HTTPS validation."
                ),
                VideoChapter(
                    id = "v1_c3",
                    title = "Least Privilege at the OS Boundary",
                    startMs = 330_000L,
                    timestampLabel = "05:30",
                    durationLabel = "02:30",
                    keyPoints = listOf(
                        "Standard user accounts limit accidental damage.",
                        "Keeping software updated closes known vulnerabilities early."
                    ),
                    scriptSummary = "Every running program inherits its user's permissions. Running daily tasks as a standard non-admin user contains mistakes before attackers can abuse elevated privileges."
                )
            ),
            definitions = listOf(
                GlossaryTerm("Packet", "A formatted unit of data carried across a network with routing headers and payload."),
                GlossaryTerm("Router", "A network device forwarding packets between different IP networks using routing tables.")
            ),
            examples = listOf(
                "Opening an HTTPS banking site sends encrypted TCP segments wrapped inside IP packets through your home router."
            ),
            quiz = listOf(
                QuizQuestion(
                    prompt = "Which device forwards traffic between two different IP subnets?",
                    options = listOf("Router", "Monitor cable", "USB flash drive", "Keyboard controller"),
                    correctIndex = 0,
                    explanation = "Routers examine destination IP addresses and route packets between distinct networks."
                ),
                QuizQuestion(
                    prompt = "Why should everyday work run under a standard account instead of root/Administrator?",
                    options = listOf("It limits the blast radius if a program misbehaves or is compromised", "It doubles CPU clock speed", "It removes the need for backups", "It turns off encryption"),
                    correctIndex = 0,
                    explanation = "Least privilege ensures compromised apps cannot modify core OS files or system-wide settings."
                )
            )
        ),
        VideoLesson(
            id = "vid_02",
            orderNumber = 2,
            title = "IP Addresses, DNS & Ports",
            subtitle = "Public vs RFC 1918 private ranges, DNS lookups, and service ports",
            difficulty = DifficultyLevel.BEGINNER,
            tutorCategory = TutorCategory.NETWORKING,
            estimatedMinutes = 9,
            licenseLabel = "CYBER GUARD Original Curriculum",
            chapters = listOf(
                VideoChapter(
                    id = "v2_c1",
                    title = "Public vs Private RFC 1918 IPs",
                    startMs = 0L,
                    timestampLabel = "00:00",
                    durationLabel = "03:00",
                    keyPoints = listOf(
                        "10.0.0.0/8, 172.16.0.0/12, and 192.168.0.0/16 stay inside private LANs.",
                        "127.0.0.1 is loopback traffic staying inside the same host."
                    ),
                    scriptSummary = "Private RFC 1918 ranges let millions of homes and offices reuse addresses behind NAT gateways, while public IPs route globally across the internet."
                ),
                VideoChapter(
                    id = "v2_c2",
                    title = "How DNS Resolves Domain Names",
                    startMs = 180_000L,
                    timestampLabel = "03:00",
                    durationLabel = "03:00",
                    keyPoints = listOf(
                        "DNS maps domain names to A/AAAA IP records like a digital phonebook.",
                        "DNSSEC and encrypted DNS (DoH/DoT) protect lookups from tampering."
                    ),
                    scriptSummary = "When you visit cyberguard.edu, your resolver queries root, TLD, and authoritative nameservers to return the authentic IP address. TXT records like SPF prevent email spoofing."
                ),
                VideoChapter(
                    id = "v2_c3",
                    title = "Common TCP/UDP Ports & Exposure",
                    startMs = 360_000L,
                    timestampLabel = "06:00",
                    durationLabel = "03:00",
                    keyPoints = listOf(
                        "Port 22 = SSH, Port 443 = HTTPS, Port 53 = DNS.",
                        "Avoid leaving unencrypted Telnet (23) or FTP (21) exposed."
                    ),
                    scriptSummary = "Ports identify which service receives incoming data on a host. Defenders audit open ports and replace legacy plaintext ports like 23 with encrypted alternatives like SSH on 22."
                )
            ),
            definitions = listOf(
                GlossaryTerm("DNS (Domain Name System)", "Distributed directory translating human-readable names into IP addresses."),
                GlossaryTerm("RFC 1918", "Standard reserving 10.0.0.0/8, 172.16.0.0/12, and 192.168.0.0/16 for private networks.")
            ),
            examples = listOf(
                "Running 'dig example.org TXT' shows email anti-spoofing policies like v=spf1 -all."
            ),
            quiz = listOf(
                QuizQuestion(
                    prompt = "Which address is always a private RFC 1918 IPv4 address?",
                    options = listOf("10.24.8.15", "8.8.8.8", "1.1.1.1", "203.0.113.5"),
                    correctIndex = 0,
                    explanation = "10.0.0.0/8 is reserved exclusively for internal private networks under RFC 1918."
                ),
                QuizQuestion(
                    prompt = "Which port is standard for encrypted HTTPS web traffic?",
                    options = listOf("443", "23", "21", "445"),
                    correctIndex = 0,
                    explanation = "HTTPS uses TCP port 443 with TLS encryption, whereas 21 (FTP) and 23 (Telnet) send plaintext."
                )
            )
        ),
        VideoLesson(
            id = "vid_03",
            orderNumber = 3,
            title = "Linux Fundamentals",
            subtitle = "Navigation, hidden dotfiles, chmod permissions, and log inspection with grep",
            difficulty = DifficultyLevel.BEGINNER,
            tutorCategory = TutorCategory.LINUX,
            estimatedMinutes = 10,
            licenseLabel = "CYBER GUARD Original Curriculum",
            chapters = listOf(
                VideoChapter(
                    id = "v3_c1",
                    title = "Essential Directory Commands",
                    startMs = 0L,
                    timestampLabel = "00:00",
                    durationLabel = "03:20",
                    keyPoints = listOf(
                        "pwd prints working directory; ls -la reveals hidden '.' files and permissions.",
                        "cd changes folders cleanly inside your filesystem."
                    ),
                    scriptSummary = "Security analysts inspect servers from the shell. Combining ls -la shows hidden .env configs that a plain ls command hides by default."
                ),
                VideoChapter(
                    id = "v3_c2",
                    title = "Understanding rwx Permissions",
                    startMs = 200_000L,
                    timestampLabel = "03:20",
                    durationLabel = "03:20",
                    keyPoints = listOf(
                        "r=read(4), w=write(2), x=execute(1) for Owner, Group, Others.",
                        "Never set 777 on sensitive secrets or scripts."
                    ),
                    scriptSummary = "Permissions like 600 (-rw-------) allow only the owner to read and write a secret file, whereas 777 lets every local user overwrite critical executables."
                ),
                VideoChapter(
                    id = "v3_c3",
                    title = "Hunting Events in Logs with grep",
                    startMs = 400_000L,
                    timestampLabel = "06:40",
                    durationLabel = "03:20",
                    keyPoints = listOf(
                        "grep filters large auth logs in milliseconds.",
                        "Combine patterns to isolate failed SSH login bursts."
                    ),
                    scriptSummary = "Instead of scrolling thousands of log lines manually, running grep FAILED auth.log surfaces suspicious brute-force bursts immediately."
                )
            ),
            definitions = listOf(
                GlossaryTerm("ls -la", "Lists all directory entries including hidden dotfiles with ownership and permission bits."),
                GlossaryTerm("chmod 600", "Restricts file read and write access solely to its owner.")
            ),
            examples = listOf(
                "ls -l ~/.ssh confirms private key files use strict 600 (-rw-------) permissions."
            ),
            quiz = listOf(
                QuizQuestion(
                    prompt = "Which command reveals hidden files starting with a dot (e.g., .env) plus permissions?",
                    options = listOf("ls -la", "pwd", "whoami", "echo ."),
                    correctIndex = 0,
                    explanation = "-a includes hidden dotfiles and -l prints long permission metadata."
                ),
                QuizQuestion(
                    prompt = "Which tool quickly searches auth.log for lines containing 'FAILED'?",
                    options = listOf("grep FAILED auth.log", "mkdir auth.log", "touch FAILED", "clear"),
                    correctIndex = 0,
                    explanation = "grep scans files line-by-line and prints matching entries cleanly."
                )
            )
        ),
        VideoLesson(
            id = "vid_04",
            orderNumber = 4,
            title = "Ethical Cybersecurity Principles",
            subtitle = "Authorization, Rules of Engagement, CIA Triad, and responsible disclosure",
            difficulty = DifficultyLevel.BEGINNER,
            tutorCategory = TutorCategory.ETHICAL_CYBERSECURITY,
            estimatedMinutes = 7,
            licenseLabel = "CYBER GUARD Original Curriculum",
            chapters = listOf(
                VideoChapter(
                    id = "v4_c1",
                    title = "The CIA Triad in Daily Defense",
                    startMs = 0L,
                    timestampLabel = "00:00",
                    durationLabel = "02:30",
                    keyPoints = listOf(
                        "Confidentiality prevents unauthorized viewing.",
                        "Integrity prevents tampering; Availability keeps systems up."
                    ),
                    scriptSummary = "Every defensive decision balances Confidentiality, Integrity, and Availability. Encryption defends confidentiality, SHA-256 hashes prove integrity, and redundant backups safeguard availability."
                ),
                VideoChapter(
                    id = "v4_c2",
                    title = "Written Authorization & Responsible Reporting",
                    startMs = 150_000L,
                    timestampLabel = "02:30",
                    durationLabel = "04:30",
                    keyPoints = listOf(
                        "Never test live systems without written permission.",
                        "Practice inside isolated labs and report flaws privately via security contacts."
                    ),
                    scriptSummary = "Good intent never replaces written authorization. Ethical defenders always confirm scope first and share reproducible findings responsibly with maintainers."
                )
            ),
            definitions = listOf(
                GlossaryTerm("CIA Triad", "Core security model covering Confidentiality, Integrity, and Availability."),
                GlossaryTerm("Coordinated Vulnerability Disclosure", "Privately reporting security flaws to owners before public release.")
            ),
            examples = listOf(
                "Reporting an exposed S3 bucket through a vendor's published security.txt contact."
            ),
            quiz = listOf(
                QuizQuestion(
                    prompt = "What separates authorized security testing from illegal intrusion?",
                    options = listOf("Explicit written permission and clear scope from the system owner", "Using dark mode", "Testing only on weekends", "Keeping no notes"),
                    correctIndex = 0,
                    explanation = "Authorization and documented scope are mandatory before testing any system."
                )
            )
        ),
        VideoLesson(
            id = "vid_05",
            orderNumber = 5,
            title = "Web Security",
            subtitle = "Stopping SQL Injection, XSS, CSRF, and missing security headers",
            difficulty = DifficultyLevel.INTERMEDIATE,
            tutorCategory = TutorCategory.WEB_SECURITY,
            estimatedMinutes = 11,
            licenseLabel = "CYBER GUARD Original Curriculum",
            chapters = listOf(
                VideoChapter(
                    id = "v5_c1",
                    title = "Parameterized Queries Stop SQL Injection",
                    startMs = 0L,
                    timestampLabel = "00:00",
                    durationLabel = "04:00",
                    keyPoints = listOf(
                        "Never concatenate user strings directly into SQL queries.",
                        "Bind parameters with PreparedStatement placeholders (?)."
                    ),
                    scriptSummary = "SQL injection happens when untrusted input alters SQL structure. Parameterized queries keep code and data strictly separate inside the database driver."
                ),
                VideoChapter(
                    id = "v5_c2",
                    title = "HTML Escaping & Content-Security-Policy (XSS)",
                    startMs = 240_000L,
                    timestampLabel = "04:00",
                    durationLabel = "04:00",
                    keyPoints = listOf(
                        "Context-aware output encoding prevents browser script execution.",
                        "CSP restricts where scripts can load from."
                    ),
                    scriptSummary = "Converting '<' to '&lt;' guarantees comment text displays harmlessly instead of executing JavaScript. Adding a strict CSP provides defense-in-depth."
                ),
                VideoChapter(
                    id = "v5_c3",
                    title = "Cookie Flags & Response Headers",
                    startMs = 480_000L,
                    timestampLabel = "08:00",
                    durationLabel = "03:00",
                    keyPoints = listOf(
                        "HttpOnly hides session cookies from JavaScript.",
                        "HSTS enforces HTTPS; X-Frame-Options: DENY blocks clickjacking."
                    ),
                    scriptSummary = "Setting HttpOnly, Secure, and SameSite cookie attributes shields user sessions even if an unexpected script slips into a page."
                )
            ),
            definitions = listOf(
                GlossaryTerm("PreparedStatement", "Parameterized SQL template separating query structure from bound data values."),
                GlossaryTerm("CSP", "Content-Security-Policy header restricting trusted script and resource origins.")
            ),
            examples = listOf(
                "Using 'SELECT role FROM users WHERE email = ?' instead of string concatenation."
            ),
            quiz = listOf(
                QuizQuestion(
                    prompt = "Which technique reliably prevents SQL Injection?",
                    options = listOf("Parameterized queries with bound placeholders", "Removing spaces client-side", "Renaming SQL tables", "Storing queries in Base64"),
                    correctIndex = 0,
                    explanation = "Bound parameters treat user input strictly as data, never executable SQL."
                )
            )
        ),
        VideoLesson(
            id = "vid_06",
            orderNumber = 6,
            title = "Cryptography",
            subtitle = "Encryption vs Hashing vs Encoding, AES-GCM, RSA, and salted passwords",
            difficulty = DifficultyLevel.INTERMEDIATE,
            tutorCategory = TutorCategory.CRYPTOGRAPHY,
            estimatedMinutes = 10,
            licenseLabel = "CYBER GUARD Original Curriculum",
            chapters = listOf(
                VideoChapter(
                    id = "v6_c1",
                    title = "Encoding vs Encryption vs Hashing",
                    startMs = 0L,
                    timestampLabel = "00:00",
                    durationLabel = "03:30",
                    keyPoints = listOf(
                        "Base64 is reversible encoding with NO secrecy.",
                        "Hashing (SHA-256) is one-way; Encryption (AES) uses keys."
                    ),
                    scriptSummary = "Never confuse Base64 with encryption! Anyone can decode Base64 in seconds. Use authenticated AES-GCM for confidentiality and Argon2id/bcrypt for passwords."
                ),
                VideoChapter(
                    id = "v6_c2",
                    title = "Salted Password Hashing & Asymmetric TLS",
                    startMs = 210_000L,
                    timestampLabel = "03:30",
                    durationLabel = "06:30",
                    keyPoints = listOf(
                        "Unique random salts stop rainbow-table lookups.",
                        "TLS uses asymmetric certificates to agree on fast symmetric session keys."
                    ),
                    scriptSummary = "Even identical passwords produce completely different hashes when paired with a unique per-user salt and slow memory-hard hashing like Argon2id."
                )
            ),
            definitions = listOf(
                GlossaryTerm("Salt", "Unique random bytes added before hashing each password to prevent precomputed attacks."),
                GlossaryTerm("Authenticated Encryption", "Cipher modes like AES-GCM protecting both confidentiality and tamper integrity.")
            ),
            examples = listOf(
                "Storing user passphrases via Argon2id with unique 16-byte salts."
            ),
            quiz = listOf(
                QuizQuestion(
                    prompt = "Why is Base64 unsafe for protecting confidential passwords?",
                    options = listOf("Base64 is a public reversible encoding with no secret key", "Base64 only accepts emojis", "Base64 deletes half the text", "Base64 requires hardware TPM"),
                    correctIndex = 0,
                    explanation = "Base64 only translates bytes into ASCII text; anyone can decode it instantly."
                )
            )
        ),
        VideoLesson(
            id = "vid_07",
            orderNumber = 7,
            title = "Firewalls & Network Defence",
            subtitle = "Default-deny rules, VPN segmentation, IDS/IPS, and Zero Trust zones",
            difficulty = DifficultyLevel.INTERMEDIATE,
            tutorCategory = TutorCategory.NETWORKING,
            estimatedMinutes = 9,
            licenseLabel = "CYBER GUARD Original Curriculum",
            chapters = listOf(
                VideoChapter(
                    id = "v7_c1",
                    title = "Default-Deny Firewall Design",
                    startMs = 0L,
                    timestampLabel = "00:00",
                    durationLabel = "04:30",
                    keyPoints = listOf(
                        "Deny everything by default; allow only explicitly needed ports and sources.",
                        "Never expose admin ports like SSH (22) or SMB (445) to 0.0.0.0/0."
                    ),
                    scriptSummary = "A strong firewall starts with default-deny. Customers only need HTTPS (443), while internal SSH management stays restricted to an authenticated admin VPN subnet."
                ),
                VideoChapter(
                    id = "v7_c2",
                    title = "Segmentation & Lateral Movement Defense",
                    startMs = 270_000L,
                    timestampLabel = "04:30",
                    durationLabel = "04:30",
                    keyPoints = listOf(
                        "Isolate databases and guest Wi-Fi into separate VLANs.",
                        "Use Zero Trust per-request authentication even inside internal networks."
                    ),
                    scriptSummary = "Network segmentation stops a single compromised laptop from pivoting directly into finance or database servers."
                )
            ),
            definitions = listOf(
                GlossaryTerm("Default-Deny", "Firewall posture rejecting all traffic unless explicitly matched by an allow rule."),
                GlossaryTerm("Network Segmentation", "Dividing a network into isolated zones with strict east-west access policies.")
            ),
            examples = listOf(
                "Allow TCP 443 from 0.0.0.0/0, allow TCP 22 only from 10.8.0.0/24 VPN, deny TCP 445 globally."
            ),
            quiz = listOf(
                QuizQuestion(
                    prompt = "Which firewall rule safely protects administrative SSH access?",
                    options = listOf("Allow TCP 22 only from the verified Admin VPN subnet and deny public internet", "Open TCP 22 to 0.0.0.0/0", "Allow SMB 445 worldwide", "Disable firewall logging"),
                    correctIndex = 0,
                    explanation = "Restricting SSH to trusted VPN ranges eliminates public brute-force and scanning noise."
                )
            )
        ),
        VideoLesson(
            id = "vid_08",
            orderNumber = 8,
            title = "Secure Coding",
            subtitle = "Eliminating hardcoded secrets, weak RNG, and path traversal flaws",
            difficulty = DifficultyLevel.INTERMEDIATE,
            tutorCategory = TutorCategory.SECURE_CODING,
            estimatedMinutes = 9,
            licenseLabel = "CYBER GUARD Original Curriculum",
            chapters = listOf(
                VideoChapter(
                    id = "v8_c1",
                    title = "Secrets & Cryptographic Randomness",
                    startMs = 0L,
                    timestampLabel = "00:00",
                    durationLabel = "04:30",
                    keyPoints = listOf(
                        "Keep private API keys out of mobile APK source code and Git repos.",
                        "Use SecureRandom instead of java.util.Random for tokens."
                    ),
                    scriptSummary = "APK files can be decompiled in seconds. Keep secrets on secure backends or App Check, and always use SecureRandom for session IDs and tokens."
                ),
                VideoChapter(
                    id = "v8_c2",
                    title = "Input Validation & Canonical File Paths",
                    startMs = 270_000L,
                    timestampLabel = "04:30",
                    durationLabel = "04:30",
                    keyPoints = listOf(
                        "Reject '../' path traversal before writing user-uploaded files.",
                        "Verify canonical path starts with the intended sandbox directory."
                    ),
                    scriptSummary = "Validating canonical paths stops malicious filenames like ../../etc/passwd from escaping an upload directory."
                )
            ),
            definitions = listOf(
                GlossaryTerm("SecureRandom", "Cryptographically strong random generator unpredictable for session tokens."),
                GlossaryTerm("Path Traversal", "Abusing '../' sequences to escape the intended storage directory.")
            ),
            examples = listOf(
                "Using canonicalFile.toPath().startsWith(uploadsDir.toPath()) before saving files."
            ),
            quiz = listOf(
                QuizQuestion(
                    prompt = "Why should session tokens never be generated with standard java.util.Random?",
                    options = listOf("Its output sequence can be predicted from observed samples", "It only works on Linux", "It crashes over HTTPS", "It creates 50MB strings"),
                    correctIndex = 0,
                    explanation = "Use java.security.SecureRandom for unpredictable cryptographic tokens."
                )
            )
        ),
        VideoLesson(
            id = "vid_09",
            orderNumber = 9,
            title = "Digital Forensics",
            subtitle = "Order of volatility, magic bytes, and SHA-256 chain-of-custody verification",
            difficulty = DifficultyLevel.ADVANCED,
            tutorCategory = TutorCategory.DIGITAL_FORENSICS,
            estimatedMinutes = 10,
            licenseLabel = "CYBER GUARD Original Curriculum",
            chapters = listOf(
                VideoChapter(
                    id = "v9_c1",
                    title = "Acquisition & Order of Volatility",
                    startMs = 0L,
                    timestampLabel = "00:00",
                    durationLabel = "05:00",
                    keyPoints = listOf(
                        "Capture RAM and live network connections before powering off.",
                        "Hash disk images immediately with SHA-256."
                    ),
                    scriptSummary = "Investigators always work from read-only copies and verify SHA-256 checksums before and after analysis so evidence stays intact in court or audits."
                ),
                VideoChapter(
                    id = "v9_c2",
                    title = "Spotting Disguised Files via Magic Bytes",
                    startMs = 300_000L,
                    timestampLabel = "05:00",
                    durationLabel = "05:00",
                    keyPoints = listOf(
                        "Real PDFs start with hex 25 50 44 46 (%PDF).",
                        "Linux executables start with 7F 45 4C 46 (.ELF) even if renamed .pdf."
                    ),
                    scriptSummary = "Extensions can be renamed easily, so forensic analysts inspect binary magic headers to detect executables disguised as harmless documents."
                )
            ),
            definitions = listOf(
                GlossaryTerm("Chain of Custody", "Cryptographically verified record tracking who handled evidence and proving zero tampering."),
                GlossaryTerm("Magic Bytes", "Signature bytes at a file's start identifying its true binary format.")
            ),
            examples = listOf(
                "Checking SHA-256 before & after copying log archives confirms zero modification."
            ),
            quiz = listOf(
                QuizQuestion(
                    prompt = "A file named 'report.pdf' begins with hex bytes 7F 45 4C 46. What is it?",
                    options = listOf("An ELF executable disguised with a .pdf extension", "A standard PDF document", "An empty text file", "A PNG photograph"),
                    correctIndex = 0,
                    explanation = "7F 45 4C 46 spells 0x7F 'ELF', the magic header for Linux binaries."
                )
            )
        ),
        VideoLesson(
            id = "vid_10",
            orderNumber = 10,
            title = "Incident Response",
            subtitle = "Identification, Containment, Eradication, Recovery & Lessons Learned",
            difficulty = DifficultyLevel.ADVANCED,
            tutorCategory = TutorCategory.INCIDENT_RESPONSE,
            estimatedMinutes = 10,
            licenseLabel = "CYBER GUARD Original Curriculum",
            chapters = listOf(
                VideoChapter(
                    id = "v10_c1",
                    title = "Triage & Safe Containment",
                    startMs = 0L,
                    timestampLabel = "00:00",
                    durationLabel = "05:00",
                    keyPoints = listOf(
                        "Verify alerts first; don't wipe volatile memory blindly.",
                        "Isolate the affected host via EDR instead of shutting down an entire company."
                    ),
                    scriptSummary = "Containment stops lateral spread swiftly while preserving volatile forensic clues for root-cause investigation."
                ),
                VideoChapter(
                    id = "v10_c2",
                    title = "Eradication, Recovery & Post-Incident Hardening",
                    startMs = 300_000L,
                    timestampLabel = "05:00",
                    durationLabel = "05:00",
                    keyPoints = listOf(
                        "Revoke compromised tokens and remove persistence mechanisms.",
                        "Restore from verified clean backups and patch the entry gap."
                    ),
                    scriptSummary = "Returning a machine online before rotating leaked credentials and clearing persistence simply invites re-compromise."
                )
            ),
            definitions = listOf(
                GlossaryTerm("Containment", "Limiting an active security incident's spread without needlessly destroying forensic telemetry."),
                GlossaryTerm("Persistence", "Scheduled tasks, keys, or accounts left behind to regain access after reboot.")
            ),
            examples = listOf(
                "Network-quarantining an infected workstation while rotating phished SSO tokens."
            ),
            quiz = listOf(
                QuizQuestion(
                    prompt = "Why should compromised credentials be rotated BEFORE bringing systems back online?",
                    options = listOf("To stop attackers from immediately re-entering during recovery", "To reduce screen brightness", "To skip malware scanning", "To delete firewall logs"),
                    correctIndex = 0,
                    explanation = "Eradication requires closing both the vulnerability and any stolen access tokens."
                )
            )
        ),
        VideoLesson(
            id = "vid_11",
            orderNumber = 11,
            title = "API Security",
            subtitle = "Fixing BOLA/IDOR, enforcing JWT claims, and protecting endpoints with rate limits",
            difficulty = DifficultyLevel.ADVANCED,
            tutorCategory = TutorCategory.WEB_SECURITY,
            estimatedMinutes = 10,
            licenseLabel = "CYBER GUARD Original Curriculum",
            chapters = listOf(
                VideoChapter(
                    id = "v11_c1",
                    title = "Authentication vs Object-Level Authorization (BOLA)",
                    startMs = 0L,
                    timestampLabel = "00:00",
                    durationLabel = "05:00",
                    keyPoints = listOf(
                        "Authentication checks WHO you are; Authorization checks WHAT you own.",
                        "Always verify record.ownerId == authenticatedUid on the server."
                    ),
                    scriptSummary = "The #1 API flaw (BOLA/IDOR) occurs when an endpoint checks a valid login token but forgets to confirm the requested invoice ID belongs to that caller."
                ),
                VideoChapter(
                    id = "v11_c2",
                    title = "Schema Validation, Rate Limiting & App Check",
                    startMs = 300_000L,
                    timestampLabel = "05:00",
                    durationLabel = "05:00",
                    keyPoints = listOf(
                        "Validate field types, sizes, and allow-lists server-side.",
                        "Apply per-user rate limits and App Check attestation to curb automated abuse."
                    ),
                    scriptSummary = "Rate limiting, strict server-side rules, and App Check protect APIs against brute-force enumeration and automated scraping."
                )
            ),
            definitions = listOf(
                GlossaryTerm("BOLA / IDOR", "Broken Object Level Authorization — accessing another user's record by changing an ID parameter."),
                GlossaryTerm("App Check", "Firebase attestation verifying requests originate from your genuine unmodified app.")
            ),
            examples = listOf(
                "Enforcing 'allow get: if request.auth.uid == userId' in Firestore security rules."
            ),
            quiz = listOf(
                QuizQuestion(
                    prompt = "How do you fix a BOLA (IDOR) vulnerability on GET /api/invoices/{id}?",
                    options = listOf("Check server-side that invoice.ownerId matches the authenticated user's UID", "Hide the ID in Base64", "Only fix the client UI button", "Switch to HTTP"),
                    correctIndex = 0,
                    explanation = "Server-side ownership verification per resource prevents unauthorized horizontal access."
                )
            )
        )
    )

    fun getVideoById(id: String): VideoLesson? = videos.firstOrNull { it.id == id }
}
