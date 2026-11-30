package uk.ac.tees.mad.s3633826.pocketplant.navigation

object Destinations {
    const val SPLASH = "splash"
    const val MY_PLANTS = "my_plants"
    const val ADD_PLANT = "add_plant"
    const val PLANT_DETAIL = "plant/{plantId}"

    fun plantDetail(id: Long) = "plant/$id"
}
