package com.example.ui.labs

data class TerminalLine(
    val text: String,
    val isCommand: Boolean = false,
    val isError: Boolean = false
)

data class LinuxTerminalState(
    val currentDir: String = "/home/cyberlearner",
    val lines: List<TerminalLine> = listOf(
        TerminalLine("CYBERNEX Sandbox Shell v1.0 (Isolated Virtual FS)"),
        TerminalLine("Type 'help' to list safe educational commands.")
    ),
    val task1FoundHiddenEnv: Boolean = false,
    val task2InspectedAuthLog: Boolean = false,
    val task3CheckedPermissions: Boolean = false,
    val exited: Boolean = false
) {
    val solvedCount: Int
        get() = listOf(task1FoundHiddenEnv, task2InspectedAuthLog, task3CheckedPermissions).count { it }
}

class LinuxTerminalEngine {

    private data class VFile(
        val content: String,
        val permissions: String
    )

    private val dirs = mapOf(
        "/home/cyberlearner" to listOf("Documents", "Labs", "Logs", ".env.sample"),
        "/home/cyberlearner/Documents" to listOf("notes.txt", "ethics_policy.txt"),
        "/home/cyberlearner/Labs" to listOf("README.txt", "key_backup.pem"),
        "/home/cyberlearner/Logs" to listOf("auth.log", "firewall.log")
    )

    private val files = mutableMapOf(
        "/home/cyberlearner/.env.sample" to VFile(
            content = "# Sample config (never commit real secrets)\nAPP_ENV=sandbox\nLOG_LEVEL=INFO",
            permissions = "-rw-r--r--"
        ),
        "/home/cyberlearner/Documents/notes.txt" to VFile(
            content = "Tip: Always inspect /home/cyberlearner/Logs/auth.log for failed SSH logins.",
            permissions = "-rw-r--r--"
        ),
        "/home/cyberlearner/Documents/ethics_policy.txt" to VFile(
            content = "CYBERNEX Rule #1: Test only authorized, isolated simulation targets.",
            permissions = "-rw-r--r--"
        ),
        "/home/cyberlearner/Labs/README.txt" to VFile(
            content = "Mission:\n1) Run 'ls -la' in home to spot hidden files.\n2) Check 'Logs/auth.log' with grep FAILED.\n3) Run 'ls -l Labs' to inspect key_backup.pem permissions.",
            permissions = "-rw-r--r--"
        ),
        "/home/cyberlearner/Labs/key_backup.pem" to VFile(
            content = "-----BEGIN SANDBOX DEMO KEY-----\nFICTIONAL_SIMULATION_KEY_DO_NOT_USE\n-----END SANDBOX DEMO KEY-----",
            permissions = "-rw-------"
        ),
        "/home/cyberlearner/Logs/auth.log" to VFile(
            content = """
                2026-12-10 08:11:02 sshd[410]: Accepted publickey for cyberlearner from 10.0.2.15
                2026-12-10 08:14:19 sshd[412]: FAILED password for admin from 198.51.100.44 port 55201
                2026-12-10 08:14:21 sshd[412]: FAILED password for admin from 198.51.100.44 port 55204
                2026-12-10 08:14:23 sshd[412]: FAILED password for root from 198.51.100.44 port 55209
                2026-12-10 08:16:00 sshd[418]: Accepted publickey for analyst from 10.0.2.20
            """.trimIndent(),
            permissions = "-rw-r-----"
        ),
        "/home/cyberlearner/Logs/firewall.log" to VFile(
            content = "DROP IN=eth0 SRC=198.51.100.44 DST=10.0.1.10 PROTO=TCP DPT=23",
            permissions = "-rw-r-----"
        )
    )

    fun execute(state: LinuxTerminalState, rawInput: String): LinuxTerminalState {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return state

        val promptLine = TerminalLine("${formatPrompt(state.currentDir)} $trimmed", isCommand = true)
        val parts = trimmed.split(Regex("\\s+"))
        val cmd = parts[0]
        val args = parts.drop(1)

        var next = state.copy(
            lines = state.lines + promptLine,
            exited = false
        )

        when (cmd) {
            "help" -> {
                next = appendOutput(
                    next,
                    """
                    Available safe commands:
                      help               Show this command list
                      ls [-la | -l]      List files in current or target directory
                      cd <dir>           Change directory (.., ~, Documents, Labs, Logs)
                      pwd                Print working directory
                      whoami             Show current sandbox user
                      id                 Show sandbox UID/GID
                      cat <file>         Read a fictional file
                      head <file>        Show first lines of a file
                      grep <word> <file> Search for pattern in a file
                      ps                 Show simulated processes
                      uname -a           Show simulated kernel info
                      clear              Clear terminal output
                      exit               Reset session view
                    """.trimIndent()
                )
            }

            "clear" -> {
                return next.copy(lines = emptyList())
            }

            "exit" -> {
                return next.copy(
                    lines = next.lines + TerminalLine("Session paused. Type any command to resume."),
                    exited = true
                )
            }

            "pwd" -> {
                next = appendOutput(next, state.currentDir)
            }

            "whoami" -> {
                next = appendOutput(next, "cyberlearner")
            }

            "id" -> {
                next = appendOutput(next, "uid=1000(cyberlearner) gid=1000(cyberlearner) groups=1000(cyberlearner),27(sandbox)")
            }

            "uname" -> {
                next = appendOutput(next, "Linux cybernex-sandbox 6.8.0-generic #1 SMP PREEMPT x86_64 GNU/Linux")
            }

            "ps" -> {
                next = appendOutput(
                    next,
                    "  PID TTY          TIME CMD\n  101 pts/0    00:00:00 bash\n  204 ?        00:00:01 sshd\n  309 ?        00:00:00 nginx\n  415 pts/0    00:00:00 ps"
                )
            }

            "ls" -> {
                val showAll = args.any { it.contains("a") }
                val longFormat = args.any { it.contains("l") }
                val targetArg = args.firstOrNull { !it.startsWith("-") }
                val targetDir = resolvePath(state.currentDir, targetArg ?: ".")
                val entries = dirs[targetDir]
                if (entries == null) {
                    next = appendError(next, "ls: cannot access '${targetArg ?: targetDir}': No such directory")
                } else {
                    val visible = if (showAll) entries else entries.filterNot { it.startsWith(".") }
                    val formatted = if (longFormat) {
                        visible.joinToString("\n") { name ->
                            val full = "$targetDir/$name"
                            if (dirs.containsKey(full)) {
                                "drwxr-xr-x  2 cyberlearner cyberlearner 4096 Dec 12 $name"
                            } else {
                                val perms = files[full]?.permissions ?: "-rw-r--r--"
                                "$perms  1 cyberlearner cyberlearner  256 Dec 12 $name"
                            }
                        }
                    } else {
                        visible.joinToString("  ")
                    }
                    next = appendOutput(next, formatted.ifEmpty { "(empty)" })
                    if (showAll && targetDir == "/home/cyberlearner") {
                        next = next.copy(task1FoundHiddenEnv = true)
                    }
                    if (longFormat && targetDir == "/home/cyberlearner/Labs") {
                        next = next.copy(task3CheckedPermissions = true)
                    }
                }
            }

            "cd" -> {
                val target = args.firstOrNull() ?: "~"
                val resolved = resolvePath(state.currentDir, target)
                if (dirs.containsKey(resolved)) {
                    next = next.copy(currentDir = resolved)
                } else {
                    next = appendError(next, "cd: $target: No such directory")
                }
            }

            "cat", "head" -> {
                val fileArg = args.firstOrNull()
                if (fileArg == null) {
                    next = appendError(next, "$cmd: missing file operand")
                } else {
                    val resolved = resolvePath(state.currentDir, fileArg)
                    val file = files[resolved]
                    if (file == null) {
                        next = appendError(next, "$cmd: $fileArg: No such file")
                    } else {
                        val text = if (cmd == "head") {
                            file.content.lines().take(3).joinToString("\n")
                        } else {
                            file.content
                        }
                        next = appendOutput(next, text)
                        if (resolved == "/home/cyberlearner/Logs/auth.log") {
                            next = next.copy(task2InspectedAuthLog = true)
                        }
                    }
                }
            }

            "grep" -> {
                if (args.size < 2) {
                    next = appendError(next, "Usage: grep <pattern> <file>")
                } else {
                    val pattern = args[0]
                    val fileArg = args[1]
                    val resolved = resolvePath(state.currentDir, fileArg)
                    val file = files[resolved]
                    if (file == null) {
                        next = appendError(next, "grep: $fileArg: No such file")
                    } else {
                        val matches = file.content.lines().filter {
                            it.contains(pattern, ignoreCase = true)
                        }
                        next = if (matches.isEmpty()) {
                            appendOutput(next, "(no matches found for '$pattern')")
                        } else {
                            appendOutput(next, matches.joinToString("\n"))
                        }
                        if (resolved == "/home/cyberlearner/Logs/auth.log" &&
                            pattern.equals("FAILED", ignoreCase = true)
                        ) {
                            next = next.copy(task2InspectedAuthLog = true)
                        }
                    }
                }
            }

            "chmod" -> {
                if (args.size < 2) {
                    next = appendError(next, "Usage: chmod <mode> <file>")
                } else {
                    val mode = args[0]
                    val fileArg = args[1]
                    val resolved = resolvePath(state.currentDir, fileArg)
                    val file = files[resolved]
                    if (file == null) {
                        next = appendError(next, "chmod: cannot access '$fileArg': No such file")
                    } else if (mode !in listOf("600", "644", "400", "700", "755")) {
                        next = appendError(next, "chmod: sandbox allows safe modes 400, 600, 644, 700, 755")
                    } else {
                        val newPerms = when (mode) {
                            "600" -> "-rw-------"
                            "400" -> "-r--------"
                            "644" -> "-rw-r--r--"
                            "700" -> "-rwx------"
                            else -> "-rwxr-xr-x"
                        }
                        files[resolved] = file.copy(permissions = newPerms)
                        next = appendOutput(next, "Updated permissions on $fileArg to $newPerms")
                        if (resolved.endsWith("key_backup.pem")) {
                            next = next.copy(task3CheckedPermissions = true)
                        }
                    }
                }
            }

            else -> {
                next = appendError(
                    next,
                    "Command '$cmd' is not enabled in this educational sandbox. Type 'help'."
                )
            }
        }

        return next
    }

    private fun resolvePath(currentDir: String, input: String): String {
        if (input == "~" || input == "/") return "/home/cyberlearner"
        if (input == ".") return currentDir
        if (input == "..") {
            return if (currentDir == "/home/cyberlearner") {
                "/home/cyberlearner"
            } else {
                currentDir.substringBeforeLast("/", "/home/cyberlearner")
            }
        }
        val clean = input.trimEnd('/')
        if (clean.startsWith("/home/cyberlearner")) return clean
        return "$currentDir/$clean"
    }

    private fun formatPrompt(dir: String): String {
        val short = if (dir == "/home/cyberlearner") "~" else "~" + dir.removePrefix("/home/cyberlearner")
        return "cyberlearner@lab:$short$"
    }

    private fun appendOutput(state: LinuxTerminalState, output: String): LinuxTerminalState {
        val newLines = output.lines().map { TerminalLine(it) }
        return state.copy(lines = state.lines + newLines)
    }

    private fun appendError(state: LinuxTerminalState, error: String): LinuxTerminalState {
        return state.copy(lines = state.lines + TerminalLine(error, isError = true))
    }
}
