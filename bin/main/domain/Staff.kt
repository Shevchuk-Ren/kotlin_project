package domain

class Staff(name: String, role: String, skills: Set<String>) {
    val staffId: Int = NextStaffId++
        
    var role: String = role
        private set
        
    private val setOfSkills = skills.toMutableSet()
    
    companion object {
        private var NextStaffId = 1
    }
}