package axg8935.rit.edu.quizit.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Chapter::class, Part::class, Question::class,
        ChapterProgress::class, LeaderboardEntry::class, Reward::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun quizDao(): QuizDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "quizit_database"
                )
                    .addCallback(AppDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.quizDao())
                }
            }
        }

        suspend fun populateDatabase(quizDao: QuizDao) {
            try {
                quizDao.clearLeaderboard()
            } catch (e: Exception) {
            }

            val chapters = listOf(
                Chapter(1, "Chapter 1: Programming Fundamentals"),
                Chapter(2, "Chapter 2: Software Engineering & DevOps"),
                Chapter(3, "Chapter 3: Systems, Networking & Security"),
                Chapter(4, "Chapter 4: Emerging Tech & Final Integration")
            )
            quizDao.insertChapters(chapters)

            val rewards = listOf(
                Reward(1, "True mastery begins when the fundamentals no longer feel basic."),
                Reward(
                    2,
                    "To build well is to engineer with foresight, and to deploy is to trust the invisible."
                ),
                Reward(
                    3,
                    "Security lies not in walls, but in understanding the systems that bind us."
                ),
                Reward(4, "The future belongs to those who integrate the known with the emerging.")
            )
            quizDao.insertRewards(rewards)

            val parts = mutableListOf<Part>()
            val questions = mutableListOf<Question>()

            val chapterKeyPartLetters = mapOf(
                1 to listOf("C", "I", "P", "H", "E", "R"),
                2 to listOf("S", "O", "C", "K", "E", "T"),
                3 to listOf("K", "E", "R", "N", "E", "L"),
                4 to listOf("V", "E", "C", "T", "O", "R")
            )

            var partIdCounter = 1

            fun addShuffledQuestion(
                parentId: Int,
                text: String,
                options: List<String>,
                originalCorrectIndex: Int,
                key: String
            ) {
                val originalCorrectText = options[originalCorrectIndex]
                val shuffledOptions = options.shuffled()
                val newCorrectIndex = shuffledOptions.indexOf(originalCorrectText)
                questions.add(
                    Question(
                        parentPartId = parentId,
                        text = text,
                        options = shuffledOptions,
                        correctAnswerIndex = newCorrectIndex,
                        keyPart = key
                    )
                )
            }

            val chapter1Id = 1
            val keyLetters1 = chapterKeyPartLetters[chapter1Id]!!

            var currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter1Id,
                    "Part 1",
                    1
                )
            );
            var keyLetter = keyLetters1[0]
            addShuffledQuestion(
                currentPartId,
                "What keyword is commonly used to declare a variable that holds text?",
                listOf("String", "Integer", "Boolean", "Text"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Which operator performs addition?",
                listOf("+", "-", "*", "/"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "What is the typical starting point for program execution in many languages?",
                listOf("main function", "start method", "init block", "constructor"),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter1Id,
                    "Part 2",
                    2
                )
            ); keyLetter = keyLetters1[1]
            addShuffledQuestion(
                currentPartId,
                "An 'if' statement executes code based on a...",
                listOf("Condition", "Loop", "Variable", "Function"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "What does the 'else' part of an 'if-else' statement specify?",
                listOf(
                    "Code to run if the condition is false",
                    "Code to run if the condition is true",
                    "Code to run regardless",
                    "Code to loop"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Which value represents logical 'true'?",
                listOf("true", "1", "Yes", "Correct"),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter1Id,
                    "Part 3",
                    3
                )
            ); keyLetter = keyLetters1[2]
            addShuffledQuestion(
                currentPartId,
                "What type of loop repeats code a specific number of times or for each item in a collection?",
                listOf("For loop", "While loop", "If statement", "Switch case"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "A 'while' loop continues as long as its condition is...",
                listOf("True", "False", "Defined", "Changing"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "What data structure holds an ordered collection of items, often accessed by index?",
                listOf("Array / List", "Set", "Map / Dictionary", "Object"),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter1Id,
                    "Part 4",
                    4
                )
            ); keyLetter = keyLetters1[3]
            addShuffledQuestion(
                currentPartId,
                "A reusable block of code designed to perform a specific task is called a...",
                listOf("Function / Method", "Variable", "Class", "Loop"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Values passed into a function when it is called are known as...",
                listOf("Arguments", "Parameters", "Return values", "Variables"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "What keyword is often used to send a value back from a function?",
                listOf("return", "send", "output", "yield"),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter1Id,
                    "Part 5",
                    5
                )
            ); keyLetter = keyLetters1[4]
            addShuffledQuestion(
                currentPartId,
                "What does 'OOP' stand for?",
                listOf(
                    "Object-Oriented Programming",
                    "Open Operation Protocol",
                    "Online Optimized Processing",
                    "Overloaded Operator Parsing"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "A blueprint for creating objects is called a...",
                listOf("Class", "Object", "Function", "Variable"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "An instance of a class created in memory is called an...",
                listOf("Object", "Class", "Method", "Attribute"),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter1Id,
                    "Part 6",
                    6
                )
            ); keyLetter = keyLetters1[5]
            addShuffledQuestion(
                currentPartId,
                "Code comments are primarily for:",
                listOf(
                    "Human readers to understand the code",
                    "The compiler to optimize execution",
                    "The computer to run the program",
                    "Generating documentation automatically"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "In Python, what symbol starts a single-line comment?",
                listOf("#", "//", "/*", "--"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "What does 'null' or 'nil' usually represent?",
                listOf("Absence of a value", "Zero", "Empty String", "An error"),
                0,
                keyLetter
            )


            val chapter2Id = 2
            val keyLetters2 = chapterKeyPartLetters[chapter2Id]!!

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter2Id,
                    "Part 1",
                    1
                )
            ); keyLetter = keyLetters2[0]
            addShuffledQuestion(
                currentPartId,
                "What is the first phase in a traditional Software Development Life Cycle (SDLC)?",
                listOf("Requirements Gathering", "Design", "Testing", "Deployment"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Which methodology emphasizes iterative development and customer collaboration?",
                listOf("Agile", "Waterfall", "V-Model", "Spiral"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "What does 'Git' primarily manage?",
                listOf(
                    "Source code versions",
                    "Project tasks",
                    "Server configurations",
                    "Database schemas"
                ),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter2Id,
                    "Part 2",
                    2
                )
            ); keyLetter = keyLetters2[1]
            addShuffledQuestion(
                currentPartId,
                "In Scrum, who is responsible for prioritizing the product backlog?",
                listOf("Product Owner", "Scrum Master", "Development Team", "Stakeholder"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "What does 'CI' in CI/CD stand for?",
                listOf(
                    "Continuous Integration",
                    "Code Inspection",
                    "Customer Interaction",
                    "Cloud Infrastructure"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "The practice of automatically building and testing code frequently is key to:",
                listOf(
                    "Continuous Integration (CI)",
                    "Manual Testing",
                    "Waterfall Model",
                    "Requirements Analysis"
                ),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter2Id,
                    "Part 3",
                    3
                )
            ); keyLetter = keyLetters2[2]
            addShuffledQuestion(
                currentPartId,
                "What does 'CD' in CI/CD typically stand for?",
                listOf(
                    "Continuous Deployment / Delivery",
                    "Code Documentation",
                    "Configuration Database",
                    "Client Demo"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "What type of testing verifies that individual software components work correctly in isolation?",
                listOf(
                    "Unit Testing",
                    "Integration Testing",
                    "System Testing",
                    "Acceptance Testing"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Which tool is NOT typically used as a build automation tool for Java?",
                listOf("Git", "Maven", "Gradle", "Ant"),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter2Id,
                    "Part 4",
                    4
                )
            ); keyLetter = keyLetters2[3]
            addShuffledQuestion(
                currentPartId,
                "Testing the interaction and communication between different software modules is called:",
                listOf(
                    "Integration Testing",
                    "Unit Testing",
                    "Performance Testing",
                    "Security Testing"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "A formal process where developers review each other's code for errors and improvements is:",
                listOf("Code Review", "Unit Testing", "Debugging", "Deployment"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Improving the structure of existing code without changing its external behavior is known as:",
                listOf("Refactoring", "Debugging", "Compiling", "Testing"),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter2Id,
                    "Part 5",
                    5
                )
            ); keyLetter = keyLetters2[4]
            addShuffledQuestion(
                currentPartId,
                "Which tool is commonly used for containerizing applications, packaging them with dependencies?",
                listOf("Docker", "Kubernetes", "Jenkins", "Ansible"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "A 'Dockerfile' is used to:",
                listOf(
                    "Define instructions for building a Docker image",
                    "Run a Docker container",
                    "Manage Docker volumes",
                    "Connect Docker networks"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Which platform is primarily used for orchestrating containerized applications at scale?",
                listOf("Kubernetes", "Docker Compose", "Git", "Terraform"),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter2Id,
                    "Part 6",
                    6
                )
            ); keyLetter = keyLetters2[5]
            addShuffledQuestion(
                currentPartId,
                "Managing and provisioning infrastructure through code instead of manual processes is called:",
                listOf(
                    "Infrastructure as Code (IaC)",
                    "Continuous Integration",
                    "Manual Configuration",
                    "Server Administration"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Which is a popular open-source tool for Infrastructure as Code?",
                listOf("Terraform", "Docker", "Kubernetes", "Jira"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Collecting logs, metrics, and traces to understand application performance and health is known as:",
                listOf(
                    "Observability / Monitoring",
                    "Load Balancing",
                    "Database Indexing",
                    "Code Compilation"
                ),
                0,
                keyLetter
            )


            val chapter3Id = 3
            val keyLetters3 = chapterKeyPartLetters[chapter3Id]!!

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter3Id,
                    "Part 1",
                    1
                )
            ); keyLetter = keyLetters3[0]
            addShuffledQuestion(
                currentPartId,
                "What is the core component of an operating system that manages hardware resources?",
                listOf("Kernel", "Shell", "API", "File System"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Which OS component is responsible for managing how processes use the CPU?",
                listOf("Scheduler", "Memory Manager", "File System", "Device Driver"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "The mechanism that prevents user programs from directly accessing hardware is:",
                listOf(
                    "User Mode / Kernel Mode separation",
                    "Virtual Memory",
                    "System Calls",
                    "Interrupts"
                ),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter3Id,
                    "Part 2",
                    2
                )
            ); keyLetter = keyLetters3[1]
            addShuffledQuestion(
                currentPartId,
                "What system organizes how data is stored and retrieved on a storage device?",
                listOf("File System", "Memory Manager", "Process Scheduler", "Kernel"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Which is NOT a common file system?",
                listOf("HTTP", "NTFS", "ext4", "FAT32"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Permissions like 'read', 'write', 'execute' control:",
                listOf(
                    "Access to files and directories",
                    "Network speed",
                    "CPU usage",
                    "Memory allocation"
                ),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter3Id,
                    "Part 3",
                    3
                )
            ); keyLetter = keyLetters3[2]
            addShuffledQuestion(
                currentPartId,
                "What unique address identifies a device on an IP network?",
                listOf("IP Address", "MAC Address", "Port Number", "Hostname"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Which protocol provides reliable, connection-oriented data transmission?",
                listOf("TCP", "UDP", "IP", "ICMP"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "UDP is known for being:",
                listOf(
                    "Faster but less reliable than TCP",
                    "Slower but more reliable than TCP",
                    "Used for file transfer",
                    "Connection-oriented"
                ),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter3Id,
                    "Part 4",
                    4
                )
            ); keyLetter = keyLetters3[3]
            addShuffledQuestion(
                currentPartId,
                "What service translates domain names (e.g., www.google.com) into IP addresses?",
                listOf("DNS", "DHCP", "NAT", "VPN"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "What is the standard port number for HTTP (non-secure web)?",
                listOf("80", "443", "22", "21"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "HTTPS adds what layer of security compared to HTTP?",
                listOf("Encryption (SSL/TLS)", "Firewall", "Authentication", "Load Balancing"),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter3Id,
                    "Part 5",
                    5
                )
            ); keyLetter = keyLetters3[4]
            addShuffledQuestion(
                currentPartId,
                "The 'C' in the CIA triad of security stands for:",
                listOf("Confidentiality", "Certification", "Compliance", "Cryptography"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Verifying a user's identity is called:",
                listOf("Authentication", "Authorization", "Accounting", "Auditing"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Determining what actions an authenticated user is allowed to perform is called:",
                listOf("Authorization", "Authentication", "Encryption", "Logging"),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter3Id,
                    "Part 6",
                    6
                )
            ); keyLetter = keyLetters3[5]
            addShuffledQuestion(
                currentPartId,
                "An attempt to trick users into revealing sensitive information is called:",
                listOf("Phishing", "DDoS", "Malware", "Ransomware"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "What is the primary function of a network firewall?",
                listOf(
                    "Filter network traffic based on rules",
                    "Encrypt disk drives",
                    "Detect software vulnerabilities",
                    "Manage user passwords"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "What technology creates a secure, encrypted connection over a public network?",
                listOf(
                    "VPN (Virtual Private Network)",
                    "Firewall",
                    "Proxy Server",
                    "Load Balancer"
                ),
                0,
                keyLetter
            )


            val chapter4Id = 4
            val keyLetters4 = chapterKeyPartLetters[chapter4Id]!!

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter4Id,
                    "Part 1",
                    1
                )
            ); keyLetter = keyLetters4[0]
            addShuffledQuestion(
                currentPartId,
                "What field aims to create machines that mimic human intelligence?",
                listOf(
                    "Artificial Intelligence (AI)",
                    "Quantum Computing",
                    "Blockchain",
                    "Internet of Things (IoT)"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "A subset of AI focused on learning patterns from data is called:",
                listOf(
                    "Machine Learning (ML)",
                    "Computer Vision (CV)",
                    "Natural Language Processing (NLP)",
                    "Robotics"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "ML models trained on data with pre-defined correct answers use:",
                listOf(
                    "Supervised Learning",
                    "Unsupervised Learning",
                    "Reinforcement Learning",
                    "Deep Learning"
                ),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter4Id,
                    "Part 2",
                    2
                )
            ); keyLetter = keyLetters4[1]
            addShuffledQuestion(
                currentPartId,
                "Which ML algorithm is often used for classification by finding a 'line' separating data points?",
                listOf(
                    "Support Vector Machine (SVM)",
                    "K-Means Clustering",
                    "Linear Regression",
                    "Decision Tree"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Deep Learning primarily uses what type of model structure?",
                listOf(
                    "Artificial Neural Networks (ANNs)",
                    "Decision Trees",
                    "Bayesian Networks",
                    "Genetic Algorithms"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "When an ML model performs well on training data but poorly on new data, it's called:",
                listOf("Overfitting", "Underfitting", "Bias", "Variance"),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter4Id,
                    "Part 3",
                    3
                )
            ); keyLetter = keyLetters4[2]
            addShuffledQuestion(
                currentPartId,
                "A key characteristic of blockchain technology is its:",
                listOf(
                    "Decentralization and Immutability",
                    "Centralized Control",
                    "Speed in all transactions",
                    "Requirement for AI"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "What uses cryptography to secure transactions and control the creation of new units?",
                listOf("Cryptocurrency", "Database", "Web Server", "Operating System"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Self-executing contracts with the terms written directly into code on a blockchain are:",
                listOf("Smart Contracts", "APIs", "Microservices", "Virtual Machines"),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter4Id,
                    "Part 4",
                    4
                )
            ); keyLetter = keyLetters4[3]
            addShuffledQuestion(
                currentPartId,
                "Which cloud model provides hardware (VMs, storage, network) on demand?",
                listOf("IaaS", "PaaS", "SaaS", "FaaS"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "A cloud model offering a platform for developing, running, and managing applications without infrastructure complexity is:",
                listOf("PaaS", "IaaS", "SaaS", "On-Premise"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Running code in response to events without managing servers is characteristic of:",
                listOf("Serverless / FaaS", "IaaS", "Dedicated Hosting", "Virtual Private Servers"),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter4Id,
                    "Part 5",
                    5
                )
            ); keyLetter = keyLetters4[4]
            addShuffledQuestion(
                currentPartId,
                "The network of physical devices embedded with sensors and software to connect and exchange data is:",
                listOf(
                    "Internet of Things (IoT)",
                    "Artificial Intelligence (AI)",
                    "Blockchain",
                    "Cloud Computing"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Processing data closer to where it's generated, rather than sending it all to the cloud, is:",
                listOf(
                    "Edge Computing",
                    "Cloud Computing",
                    "Fog Computing",
                    "Distributed Computing"
                ),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Which lightweight protocol is commonly used for IoT device communication?",
                listOf("MQTT", "HTTP", "FTP", "SMTP"),
                0,
                keyLetter
            )

            currentPartId = partIdCounter++; parts.add(
                Part(
                    currentPartId,
                    chapter4Id,
                    "Part 6",
                    6
                )
            ); keyLetter = keyLetters4[5]
            addShuffledQuestion(
                currentPartId,
                "What unit of quantum information is analogous to a classical bit?",
                listOf("Qubit", "Quantum Gate", "Photon", "Electron"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "The '3 Vs' often associated with Big Data are Volume, Velocity, and...?",
                listOf("Variety", "Value", "Veracity", "Validity"),
                0,
                keyLetter
            )
            addShuffledQuestion(
                currentPartId,
                "Considering fairness, accountability, and transparency in AI systems falls under:",
                listOf("AI Ethics", "AI Performance", "AI Training", "AI Deployment"),
                0,
                keyLetter
            )


            quizDao.insertParts(parts)
            quizDao.insertQuestions(questions)

            chapters.forEach { chapter ->
                quizDao.upsertChapterProgress(ChapterProgress(chapterId = chapter.chapterId))
            }

            quizDao.insertLeaderboardEntry(
                LeaderboardEntry(
                    score = 0,
                    timestamp = System.currentTimeMillis(),
                    description = "Quiz Initialized"
                )
            )
        }
    }
}
