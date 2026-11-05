package repository

import domain.Staff

class StaffRepository {
    private val staffMembers = mutableMapOf<Int, Staff>()

    fun save(member: Staff) {
        staffMembers[member.staffId] = member
    }

    fun findById(id: Int): Staff? {
        return staffMembers[id]
    }

    fun findAll(): List<Staff> {
        return staffMembers.values.toList()
    }

    fun delete(id: Int): Boolean {
        return staffMembers.remove(id) != null
    }
}
