# easy-waiter


## Name

easy-waiter : Android application from my easy brand


## Description

Big Android application to manage waiter daily work in a restaurant.

- You can create the set of tables
- You can register tables for a day
- You can build our own product set classified into your own way.
- A basic classification is proposed : entry, main, dessert, beverage but you can extend
- When you describe a plate you can add sides (at a cost or not) or you can remove sides (at a cost or not)
- You can also describe the structure of delivery : bartender (for beverages), cook for main, entrycook for entries etc...  
- it is a giant app based on a hierarchic category system
- Okay not easy to configure, not easy to use, not easy at all 

## Technologies covered

- Kotlin
- KSP
- Compose
- Coroutines
- Flow
- Room (database ORM)
- Architecture (database-dao-repository-viewmodel)
- Hilt (injection framework)
- Navigation 3
- Coil (Async Image)
- External App call (Document, Camera)

- Workers (mainly)
- Notification

## Entities

- Category (managementState, hidden, label, price)
- Table (managementState, tableName, seatCount)
- Reservation (tableId, mode, customer, day, seats)
- Order (tableId, day, state, cost)
- Line (orderId, mealId, state, assigned, cost)
- LineOPtion (lineId, optionId)

## Relations 

Many relations not so easy to handle has join can be difficult (even if primary keys are used but the depth is hard to handle):
- class association Category-Category N-N with a type attribute (describe the purpose of the relation).
categories are related together using this typed class association which connects two categories together but for a given purpose
such as : entry to display as a menu, entry to display as a sub menu, just annoying children, additive option to a meal, substractive option to a meal, price for the entry or common price for the sub trees, etc...
- Reservation-Table 1-N (using primary key)
- Order-Table 1-N (using primary key)
- Line-Order-Meal 1-1 (using primary keys)
- Line-Option 1-1 (using primary key - category of an additive or substractive option)

## Special tricks

- the app notify the phone with news ... meal ready, beverage ready etc...
- managementState are stored inside some entities and some of them are timable
- first case where flexibleText are used. They allow to describe a test using predefined content (translatable) or user defined text.
- categories build a tree of informations connected with the class association. Lazy loading is just a pain. We try to load just what is required to display the current content and click after click we load the tree lazily replacing empty node children by the real content. Hard to sync state and UI. BUt it was the technical trick of this app.
- workers are created as soon as needed but they are not defined by app but in the category tree. So every thing is configurable from the app.
- workers send  a notification after some delay

## trouble

It seems that the delay in workers is wrong, and we have too many notifications 

## Dependencies

- Mainly my beloved android lib (all standard required libs)
- workers (basic and hilt)

### In libs.version.toml
    [versions]
    hassenforder-android = "XX"

    [libraries]
    fr-uha-android = { module = "fr.uha.hassenforder:easy.android", version.ref = "hassenforder.android" }

### In settings-gradle.kts

    dependencyResolutionManagement {
       repositories {
            ...
            maven(url = "https://maven.pkg.github.com/hassenforder/easy-android") {
                credentials {
                    username = providers.gradleProperty("github-user").get()
                    password = providers.gradleProperty("github-pat").get()
                }
            }
            maven(
                url = "https://jitpack.io"
            )
            ...
        }
    }

## License

Copyright © 2026 Hassenforder

Software released under the MIT license.

See the LICENSE file for more information.

https://opensource.org/licenses/MIT

## Project status

Ongoing
