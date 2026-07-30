package com.example.util

data class Quote(
    val text: String,
    val author: String = "Unknown",
    val context: String // "alarm", "focus", "unlock", "completion"
)

object Quotes {
    val defaultQuotes = listOf(
        // Original three user-supplied quotes preserved verbatim
        Quote("Time is important. Don't waste it. Go for the task you decided for now.", "Escapism User", "alarm"),
        Quote("Time never comes back. Just like an ex. Don't let this moment slip.", "Escapism User", "unlock"),
        Quote("You need to say NO to many things to achieve feats in life. This is one of those NOs.", "Escapism User", "completion"),

        // Alarm context quotes (jolt into action)
        Quote("The successful warrior is the average man, with laser-like focus.", "Bruce Lee", "alarm"),
        Quote("You will never find time for anything. If you want time, you must make it.", "Charles Buxton", "alarm"),
        Quote("Do not wait; the time will never be 'just right'. Start where you stand.", "Napoleon Hill", "alarm"),
        Quote("Today is not just another day, but another possible chance to achieve what you couldn't achieve yesterday.", "A.A. Milne", "alarm"),
        Quote("Your future is created by what you do today, not tomorrow.", "Robert Kiyosaki", "alarm"),
        Quote("Action is the foundational key to all success.", "Pablo Picasso", "alarm"),

        // Focus context quotes (keep in the zone, rotating every 60s)
        Quote("Concentrate all your thoughts upon the work at hand. The sun's rays do not burn until brought to a focus.", "Alexander Graham Bell", "focus"),
        Quote("Don't watch the clock; do what it does. Keep going.", "Sam Levenson", "focus"),
        Quote("Simplicity is the ultimate sophistication.", "Leonardo da Vinci", "focus"),
        Quote("It is not that I'm so smart, it's just that I stay with problems longer.", "Albert Einstein", "focus"),
        Quote("Where attention goes, energy flows and results show.", "T. Harv Eker", "focus"),
        Quote("Starve your distractions and feed your focus.", "Unknown", "focus"),
        Quote("The shorter way to do many things is to only do one thing at a time.", "Mozart", "focus"),
        Quote("Nothing can stop the man with the right mental attitude from achieving his goal.", "Thomas Jefferson", "focus"),
        Quote("Focus is a matter of deciding what things you're not going to do.", "John Carmack", "focus"),
        Quote("Efficiency is doing things right; effectiveness is doing the right things.", "Peter Drucker", "focus"),

        // Unlock attempt context quotes (pause and reconsider before quitting)
        Quote("He who has a why to live can bear almost any how.", "Friedrich Nietzsche", "unlock"),
        Quote("Discipline is choosing between what you want now and what you want most.", "Abraham Lincoln", "unlock"),
        Quote("You can never conquer the mountain. You can only conquer yourself.", "Jim Whittaker", "unlock"),
        Quote("Self-command is the main discipline.", "Ralph Waldo Emerson", "unlock"),
        Quote("We must all suffer from one of two pains: the pain of discipline or the pain of regret.", "Jim Rohn", "unlock"),
        Quote("It is easier to prevent bad habits than to break them.", "Benjamin Franklin", "unlock"),

        // Completion context quotes (victory screen reinforcement)
        Quote("Success is the sum of small efforts, repeated day in and day out.", "Robert Collier", "completion"),
        Quote("What you do today can improve all your tomorrows.", "Ralph Marston", "completion"),
        Quote("The only discipline that lasts is self-discipline.", "Bum Phillips", "completion"),
        Quote("To think is easy. To act is hard. But the hardest thing in the world is to act in accordance with your thinking.", "Johann Wolfgang von Goethe", "completion"),
        Quote("Beware the barrenness of a busy life. You made today count.", "Socrates", "completion")
    )

    // 60+ motivating quotes about time importance, solitude, and avoiding people for a better future
    val timeAndSolitudeQuotes = listOf(
        Quote("Time is your most non-renewable currency. Every minute focused today buys hours of freedom in your future.", "Escapism", "focus"),
        Quote("It is 100% okay to go silent on people right now. Protecting your focus hour is how you build a future they will admire.", "Escapism", "focus"),
        Quote("Do not apologize for being unreachable. The greatest architects of the future built in solitude.", "Escapism", "focus"),
        Quote("An hour of intense focus is worth a week of distracted effort. Honour your time above all else.", "Escapism", "focus"),
        Quote("People can wait. Your dreams cannot. Say no to instant replies so you can say yes to your better future.", "Escapism", "focus"),
        Quote("When you disconnect from the crowd, you connect with your destiny. Value your time fiercely.", "Escapism", "focus"),
        Quote("Solitude is not loneliness; it is the sanctuary where your future self is forged. Keep going.", "Escapism", "focus"),
        Quote("Every distraction you ignore right now adds another brick to the foundation of your success.", "Escapism", "focus"),
        Quote("Time never pauses, never resets, and never refunds. Spend this hour building something undeniable.", "Escapism", "focus"),
        Quote("It’s not arrogant to protect your peace and time—it is essential. Silence the world and elevate your focus.", "Escapism", "focus"),
        Quote("The difference between who you are and who you want to be is what you do with this exact hour.", "Escapism", "focus"),
        Quote("Temporary unavailability is the secret to permanent breakthrough. Own your 60 minutes.", "Escapism", "focus"),
        Quote("Your phone is a slot machine for other people's agendas. Close the door and work on your own.", "Escapism", "focus"),
        Quote("The crowd loves noise. Greatness demands silence. Stay in your solitude.", "Escapism", "focus"),
        Quote("If you are always available to everyone else, you will never be available for your own potential.", "Escapism", "focus"),
        Quote("Deep work is the superpower of the 21st century. Protect it like treasure.", "Cal Newport", "focus"),
        Quote("You cannot build a cathedral while checking your notifications every 5 minutes.", "Escapism", "focus"),
        Quote("Discipline is remembering what you want most over what you want right now.", "Escapism", "focus"),
        Quote("Let them wonder why you're quiet. Let your future results speak for your discipline.", "Escapism", "focus"),
        Quote("A distracted mind is an unbuilt future. Focus is your greatest leverage.", "Escapism", "focus"),
        Quote("The cost of your new life is your old habits. Say goodbye to mindless scrolling.", "Escapism", "focus"),
        Quote("Solitude is the furnace of transformation. Stay in the fire.", "Escapism", "focus"),
        Quote("Every time you resist an urge to check your phone, your willpower muscle grows stronger.", "Escapism", "focus"),
        Quote("Do not trade your dreams for temporary dopamine. Stay on the path.", "Escapism", "focus"),
        Quote("Your future self is watching you right now through memories. Make them proud.", "Escapism", "focus"),
        Quote("Peace is found when you stop trying to keep up with everyone else's timeline.", "Escapism", "focus"),
        Quote("The best revenge against doubt is relentless, uninterrupted execution.", "Escapism", "focus"),
        Quote("In a world addicted to distraction, focus is an act of rebellion.", "Escapism", "focus"),
        Quote("You don't owe anyone instant access to your time. You owe yourself dedication.", "Escapism", "focus"),
        Quote("Silence the notifications. Amplify your ambition.", "Escapism", "focus"),
        Quote("Small daily uninterrupted disciplines compound into extraordinary lifetimes.", "Escapism", "focus"),
        Quote("When you say NO to a distraction, you say YES to your freedom.", "Escapism", "focus"),
        Quote("The seed grows in the darkness of underground soil. Great work happens in quiet isolation.", "Escapism", "focus"),
        Quote("Don't let the noise of others' opinions drown out your own inner voice.", "Steve Jobs", "focus"),
        Quote("Focus is a muscle: the more you train it, the heavier weights of difficulty you can lift.", "Escapism", "focus"),
        Quote("Your time is limited, so don't waste it living someone else's life.", "Steve Jobs", "focus"),
        Quote("Solitude is where I place my newest thoughts to see if they grow.", "Escapism", "focus"),
        Quote("One hour of deep focus can accomplish what six hours of multitasking cannot.", "Escapism", "focus"),
        Quote("Be unreachable for the unimportant so you can be unstoppable for the essential.", "Escapism", "focus"),
        Quote("Great achievers are often accused of being distant. In reality, they are just close to their vision.", "Escapism", "focus"),
        Quote("Your attention is the most valuable commodity on Earth. Don't give it away for free.", "Escapism", "focus"),
        Quote("Real progress happens when nobody is watching and no notifications are ringing.", "Escapism", "focus"),
        Quote("Every minute spent scrolling is a minute stolen from your future.", "Escapism", "focus"),
        Quote("Protecting your focus is self-respect in digital form.", "Escapism", "focus"),
        Quote("The most powerful response to a distraction is intentional silence.", "Escapism", "focus"),
        Quote("Nothing worth remembering was ever built while multitasking.", "Escapism", "focus"),
        Quote("Your goals require your undivided attention. Give them what they deserve.", "Escapism", "focus"),
        Quote("Quiet the external world so your internal purpose can speak clearly.", "Escapism", "focus"),
        Quote("Focus isn't just about concentration; it's about courage to ignore the rest.", "Escapism", "focus"),
        Quote("The disciplined person is free; the undisciplined person is a slave to impulse.", "Escapism", "focus"),
        Quote("Solitude shields your mind from the mediocrity of constant conformity.", "Escapism", "focus"),
        Quote("When you master your attention, you master your destiny.", "Escapism", "focus"),
        Quote("Do not let the urgency of others override the importance of your mission.", "Escapism", "focus"),
        Quote("True calm is not the absence of storm, but peace within the focus.", "Escapism", "focus"),
        Quote("Every task completed in silence is a monument to your character.", "Escapism", "focus"),
        Quote("You can't do big things if you're constantly distracted by small things.", "Escapism", "focus"),
        Quote("Deep focus is the bridge between a dream and reality.", "Escapism", "focus"),
        Quote("Stay silent. Work hard. Let success make the noise.", "Escapism", "focus"),
        Quote("The ultimate luxury is undisturbed time to think and create.", "Escapism", "focus"),
        Quote("Your time is sacred. Defend it with everything you have.", "Escapism", "focus")
    )

    fun getSequentialFocusQuote(index: Int, customQuotes: Set<String> = emptySet()): Quote {
        val allQuotes = if (customQuotes.isNotEmpty()) {
            val userQuotes = customQuotes.map { Quote(it, "You (Personal)", "focus") }
            // Interleave user quotes with solitude quotes so personal motivations appear frequently
            val combined = mutableListOf<Quote>()
            timeAndSolitudeQuotes.forEachIndexed { i, q ->
                if (i < userQuotes.size) {
                    combined.add(userQuotes[i])
                }
                combined.add(q)
            }
            if (userQuotes.size > timeAndSolitudeQuotes.size) {
                combined.addAll(userQuotes.drop(timeAndSolitudeQuotes.size))
            }
            combined
        } else {
            timeAndSolitudeQuotes
        }
        if (allQuotes.isEmpty()) return Quote("Protect your time for a better future.", "Escapism", "focus")
        val safeIndex = (index % allQuotes.size + allQuotes.size) % allQuotes.size
        return allQuotes[safeIndex]
    }

    fun getRandomQuote(contextType: String, customQuotes: Set<String> = emptySet()): Quote {
        val pool = defaultQuotes.filter { it.context == contextType }.toMutableList()
        if (contextType == "focus") {
            pool.addAll(0, timeAndSolitudeQuotes)
            if (customQuotes.isNotEmpty()) {
                pool.addAll(customQuotes.map { Quote(it, "You", "focus") })
            }
        }
        return pool.randomOrNull() ?: Quote("Save time. Avoid distractions.", "Escapism", contextType)
    }
}
