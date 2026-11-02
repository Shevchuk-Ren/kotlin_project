package repository

import domain.CaseRescue

class RescueCaseRepository {
    private val cases = mutableMapOf<Int, CaseRescue>()
    
    fun save(rescueCase: CaseRescue) {
        cases[rescueCase.caseId] = rescueCase
    }
    
    fun findById(id: Int): CaseRescue? {
        return cases[id]
    }
    fun findAll(): List<CaseRescue> {
        return cases.values.toList()
    }
    fun delete(id: Int): Boolean {
        return cases.remove(id) != null
    }
}