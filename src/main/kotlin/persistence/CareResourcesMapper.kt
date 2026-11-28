package persistence

import domain.CareResources
import persistence.dt0.CareResourcesData


fun CareResources.toData(): CareResourcesData {
    return CareResourcesData(

    )
}

fun CareResourcesData.toDomain(): CareResources {
    return CareResources(

    )
}

