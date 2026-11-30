
package repository

import domain.CarePlan
import java.time.LocalDate

class CarePlanRepository {

    private val items = mutableMapOf<Int, CarePlan>()

    fun save(plan: CarePlan): CarePlan {
        require(
            items.values.none {
                it.date == plan.date && it.planId != plan.planId
            }
        ) {
            "A care plan already exists for ${plan.date}"
        }

        items[plan.planId] = plan
        return plan
    }

    fun findAll(): List<CarePlan> {
        return items.values
            .sortedBy { it.date }
    }

    fun findById(id: Int): CarePlan? {
        return items[id]
    }

    fun findByDate(date: LocalDate): CarePlan? {
        return items.values.find {
            it.date == date
        }
    }

    fun delete(id: Int): Boolean {
        return items.remove(id) != null
    }
}
