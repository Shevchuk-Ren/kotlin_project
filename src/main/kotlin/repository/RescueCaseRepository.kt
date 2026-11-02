package repository

import domain.CaseRescue

class RescueCaseRepository {
    private val cases = mutableMapOf<String, CaseRescue>()
    
    fun save(rescueCase: CaseRescue) {
        cases[rescueCase.caseId] = rescueCase
    }
    
    fun findById(id: String): CaseRescue? {
        return cases[id]
    }
    fun findAll(): List<CaseResque> {
        return cases.values.toList()
    }
    fun delete(id: String): Boolean {
        return cases.remove(id) != null
    }
}