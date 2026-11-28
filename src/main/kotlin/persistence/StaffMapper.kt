package persistence

import domain.Staff
import persistence.dt0.StaffData


fun Staff.toData(): StaffData {
    return StaffData(

    )
}

fun StaffData.toDomain(): Staff {
    return Staff(

    )
}

