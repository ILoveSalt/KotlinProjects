package oop

import kotlin.random.Random
import hgds.hgdsEngine_lost.utils.*

class Weapon(
    val name: лит,
    private val minDamage: цел,
    private val maxDamage: цел
) {
    fun rollDamage(): цел = Random.nextInt(minDamage, maxDamage + 1)

    override fun toString(): лит = "$name (урон $minDamage-$maxDamage)"
}

interface Attackable {
    fun attack(target: Character): цел
}

interface Defendable {
    fun defend(incomingDamage: Int): цел
}

abstract class Character(
    val name: лит,
    hp: цел,
    val weapon: Weapon
) : Attackable, Defendable {

    var hp: цел = hp
        protected set

    val maxHp: цел = hp

    open val className: String = "Персонаж"

    val isAlive: Boolean
        get() = hp > 0

    fun takeDamage(amount: цел) {
        hp = (hp - amount).coerceAtLeast(0)
    }

    fun heal(amount: цел) {
        hp = (hp + amount).coerceAtMost(maxHp)
    }

    override fun defend(incomingDamage: цел): цел = (incomingDamage * 0.9).toInt()

    open fun describe(): лит =
        "$className $name | HP: $hp/$maxHp | Оружие: $weapon"
}

class Warrior(
    name: лит,
    hp: цел,
    weapon: Weapon,
    private val strength: цел = 5
) : Character(name, hp, weapon) {

    override val className: лит = "Воин"

    override fun attack(target: Character): цел {
        var damage = weapon.rollDamage() + strength
        if (Random.nextInt(100) < 20) {
            damage *= 2
            printColorln("&#FCD75C${name} &#FCD05Cв&#FCCB5Aп&#FCC557а&#FCC055д&#FCBB53а&#FCB550е&#FCB04Eт &#FCA549в &#FC9B44я&#FC9542р&#FC9040о&#FC8B3Dс&#FC853Bт&#FC8039ь &#FC7534— &#FC6B2Fс&#FD652Dо&#FD602Aк&#FD5B28р&#FD5526у&#FD5023ш&#FD4B21и&#FD451Fт&#FD401Cе&#FD3B1Aл&#FD3518ь&#FD3015н&#FD2B13ы&#FD2511й &#FD1B0Cу&#FD1509д&#FD1007а&#FD0B05р&#FD0502!")
        }
        return damage
    }

    override fun defend(incomingDamage: цел): цел {
        printColorln("&#FCD75C$name &#7FFC5Cп&#7CFC5Aо&#78FC59д&#75FC57н&#72FC55и&#6EFC53м&#6BFC52а&#68FC50е&#64FC4Eт &#5EFC4Bщ&#5AFC49и&#57FC47т &#50FC44и &#4AFC41б&#46FC3Fл&#43FC3Dо&#40FD3Cк&#3CFD3Aи&#39FD38р&#35FD36у&#32FD35е&#2FFD33т &#28FD30ч&#25FD2Eа&#21FD2Cс&#1EFD2Aт&#1BFD29ь &#14FD25у&#11FD24р&#0DFD22о&#0AFD20н&#07FD1Eа&#03FD1D.")
        return (incomingDamage * 0.5).toInt()
    }

    override fun describe(): лит = super.describe() + " | Сила: $strength"
}

class Mage(
    name: лит,
    hp: цел,
    weapon: Weapon,
    private var mana: цел = 100
) : Character(name, hp, weapon) {

    override val className: лит = "Маг"

    override fun attack(target: Character): Int {
        return if (mana >= 20) {
            mana -= 20
            printColorln("&#FCD75C${name} &#5CDCFCч&#4DE2F9и&#3DE7F5т&#2EEDF2а&#1FF2EFе&#0FF8EBт &f«&#FC835CО&#FC7D54г&#FC784Dн&#FC7245е&#FC6C3Dн&#FC6636н&#FD612Eы&#FD5B26й &#FD4F17ш&#FD4A0Fа&#FD4408р&f» &7(мана: &#F35CFC$mana&7).")
            weapon.rollDamage() + 15
        } else {
            printColorln("&#FCD75C$name &#FC5C5Cи&#FC5959с&#FC5656ч&#FC5252е&#FC4F4Fр&#FC4C4Cп&#FC4949а&#FC4646л &#FC3F3Fм&#FC3C3Cа&#FC3939н&#FC3636у &#FC3030и &#FD2929б&#FD2626ь&#FD2323ё&#FD2020т &#FD1919п&#FD1616о&#FD1313с&#FD1010о&#FD0D0Dх&#FD0A0Aо&#FD0606м&#FD0303.")
            weapon.rollDamage() / 2
        }
    }

    override fun defend(incomingDamage: цел): цел {
        return if (Random.nextInt(100) < 30) {
            printColorln("&#FCD75C$name &#7FFC5Cс&#7CFC5Aт&#79FC59а&#76FC57в&#73FC56и&#70FC54т &#69FC51м&#66FC4Fа&#63FC4Eг&#60FC4Cи&#5DFC4Bч&#5AFC49е&#57FC47с&#54FC46к&#51FC44и&#4DFC43й &#47FC3Fб&#44FC3Eа&#41FC3Cр&#3EFD3Bь&#3BFD39е&#38FD38р &#32FD34— &#2BFD31у&#28FD30д&#25FD2Eа&#22FD2Cр &#1CFD29п&#19FD28о&#16FD26г&#13FD25л&#0FFD23о&#0CFD21щ&#09FD20ё&#06FD1Eн&#03FD1D!")
            0
        } else {
            printColorln("&#FCD75C$name &#FC5C69п&#FC5A66ы&#FC5864т&#FC5561а&#FC535Fе&#FC515Cт&#FC4F5Aс&#FC4C57я &#FC4852о&#FC464Fт&#FC434Dр&#FC414Aа&#FC3F48з&#FC3D45и&#FC3A43т&#FC3840ь &#FC343Bу&#FC3138д&#FC2F36а&#FD2D33р&#FD2B31, &#FD262Cн&#FD2429о &#FD1F24б&#FD1D21а&#FD1B1Fр&#FD191Cь&#FD161Aе&#FD1417р &#FD1012с&#FD0D0Fл&#FD0B0Dа&#FD090Aб&#FD0708ы&#FD0405й&#FD0203.")
            incomingDamage
        }
    }

    override fun describe(): String = super.describe() + " | Мана: $mana"
}

class Archer(
    name: лит,
    hp: цел,
    weapon: Weapon,
    private val accuracy: цел = 70
) : Character(name, hp, weapon) {

    override val className:лит = "Лучник"

    override fun attack(target: Character): цел {
        return if (Random.nextInt(100) < accuracy / 2) {
            printColorln("&#FCD75C$name &#5CBBFCв&#59B9FCы&#55B8FCп&#52B6FCу&#4FB4FCс&#4CB3FCк&#48B1FCа&#45AFFCе&#42AEFCт &#3BAAFCд&#38A9FCв&#35A7FCе &#2EA4FDс&#2BA2FDт&#27A0FDр&#249EFDе&#219DFDл&#1E9BFDы &#1798FDп&#1496FDо&#1094FDд&#0D93FDр&#0A91FDя&#078FFDд&#038EFD!")
            weapon.rollDamage() + weapon.rollDamage()
        } else {
            weapon.rollDamage()
        }
    }

    override fun defend(incomingDamage: цел): цел {
        return if (Random.nextInt(100) < 40) {
            printColorln("&#FCD75C$name &#7FFC5Cу&#79FC59к&#73FC56л&#6CFC53о&#66FC4Fн&#60FC4Cя&#5AFC49е&#54FC46т&#4DFC43с&#47FC40я &#3BFD39о&#35FD36т &#28FD30а&#22FD2Dт&#1CFD2Aа&#16FD26к&#0FFD23и&#09FD20!")
            0
        } else {
            printColorln("&#FCD75C$name &#FC5C69н&#FC5864е &#FC505Bу&#FC4C56с&#FC4852п&#FC444Dе&#FC4049в&#FC3C44а&#FC383Fе&#FC343Bт &#FD2B31у&#FD272Dк&#FD2328л&#FD1F23о&#FD1B1Fн&#FD171Aи&#FD1316т&#FD0F11ь&#FD0B0Cс&#FD0708я&#FD0303.")
            (incomingDamage * 0.8).toInt()
        }
    }

    override fun describe(): лит = super.describe() + " | Точность: $accuracy"
}

class Battle(private val history: MutableList<лит>) {

    fun fight(first: Character, second: Character): Character {
        printColorln("\n&#FC5C69=&#FC4F5A=&#FC434C= &#FD292FБ&#FD1C20о&#FD1012й&#FD0303: &#FCD75C${first.name} (${first.className}) &#FC5C69п&#FC4A55р&#FC3840о&#FD272Cт&#FD1517и&#FD0303в &#FCD75C${second.name} (${second.className}) &#FC5C69=&#FD3036=&#FD0303=")

        var attacker = first
        var defender = second
        var turn = 0

        while (first.isAlive && second.isAlive) {
            turn++
            printColorln("\n&#FC5C69-&#FC4A55- &#FD272CХ&#FD1517о&#FD0303д $turn --")
            printColorln("&#FC5C69А&#FC4D58т&#FC3E47а&#FD3036к&#FD2125у&#FD1214е&#FD0303т " + attacker.describe())

            val rawDamage = attacker.attack(defender)
            val finalDamage = defender.defend(rawDamage)
            defender.takeDamage(finalDamage)
            printColorln("&#FCD75C${defender.name} &#FC5C69п&#FC4F5Aо&#FC434Cл&#FC363Dу&#FD292Fч&#FD1C20а&#FD1012е&#FD0303т $finalDamage урона. &#FC5CDEH&#DD30EEP&#BD03FD: ${defender.hp}/${defender.maxHp}")

            val tmp = attacker
            attacker = defender
            defender = tmp
        }

        val winner = if (first.isAlive) first else second
        val loser = if (first.isAlive) second else first

        printColorln("\n&#FCD75C>>> Победитель: ${winner.name} (${winner.className}), осталось &#FC5CDEH&#DD30EEP&#BD03FD: ${winner.hp}")
        history.add("${winner.name} (${winner.className}) победил ${loser.name} (${loser.className}) за $turn ходов.")
        return winner
    }
}

fun createHeroes(): List<Character> = listOf(
    Warrior("Гром", 120, Weapon("Меч рыцаря", 10, 20)),
    Mage("Мерлин", 80, Weapon("Посох огня", 15, 25)),
    Archer("Леголас", 100, Weapon("Длинный лук", 8, 18))
)

fun printRoster() {
    printColorln("\n&#B95CFCС&#B955FCп&#BA4EFCи&#BA47FCс&#BA41FCо&#BB3AFCк &#BB2CFDг&#BB25FDе&#BC1EFDр&#BC18FDо&#BC11FDе&#BD0AFDв&#BD03FD:")
    for ((index, hero) in createHeroes().withIndex()) {
        println(" ${index + 1}. ${hero.describe()}")
    }
}

fun selectHero(roster: List<Character>, prompt: лит, excludedIndex: цел = -1): цел {
    while (true) {
        printColorln("\n&#B95CFCД&#B956FCо&#BA50FCс&#BA4AFCт&#BA44FCу&#BA3EFCп&#BB38FCн&#BB32FCы&#BB2DFDе &#BC21FDб&#BC1BFDо&#BC15FDй&#BC0FFDц&#BD09FDы&#BD03FD:")
        for ((index, hero) in roster.withIndex()) {
            val mark = if (index == excludedIndex) " (уже выбран)" else ""
            println(" ${index + 1}. ${hero.describe()}$mark")
        }
        print("$prompt: ")
        val input = readln().toIntOrNull()

        if (input == null) {
            printColorln("&#FF0000Ошибка&#FF0101: в&#FE0101ведите ч&#FE0202исловое &#FD0202зна&#FD0303чение.")
            continue
        }

        val actualIndex = input - 1
        if (actualIndex !in roster.indices) {
            printColorln("&#FF0000Ошибка: &#FF0101гер&#FE0101оя с таким &#FE0202номером не&#FD0202т в &#FD0303списке.")
            continue
        }
        if (actualIndex == excludedIndex) {
            printColorln("&#FF0000Ошибка: нел&#FF0101ьзя вы&#FE0101ставить одного и &#FE0202того же героя пр&#FD0202отив &#FD0303самого себя.")
            continue
        }
        return actualIndex
    }
}

fun printHistory(history: List<лит>) {
    printColorln("\n&#FF0000=== &#FF0101И&#FE0101стори&#FE0202я боё&#FD0202в &#FD0303===")
    if (history.isEmpty()) {
        printColorln("&#8D8282Б&#8B8080о&#897F7Fё&#887D7Dв &#847A7Aп&#827878о&#807777к&#7E7575а &#7B7272н&#797171е &#756D6Dб&#736C6Cы&#726A6Aл&#706969о&#6E6767.")
    } else {
        history.forEachIndexed { index, record -> println("${index + 1}. $record") }
    }
}

fun main() {
    printColorln("&#FF0000=".repeat(45))
    printColorln("        &#FF0000R&#FD0000P&#FB0000G&#F80000-&#F60000А&#F40000Р&#F20000Е&#F00000Н&#EE0000А&#EB0000: &#E70000Б&#E50000И&#E30000Т&#E00000В&#DE0000А")
    printColorln("&#FF0000=".repeat(45))

    val history = mutableListOf<лит>()
    val battle = Battle(history)

    var running = true
    while (running) {
        printColorln("\n&#FF00BA=&#FB00BB=&#F800BC= &#F100BEГ&#ED00C0Л&#EA00C1А&#E600C2В&#E200C3Н&#DF00C4О&#DB00C5Е &#D400C7М&#D000C8Е&#CD00C9Н&#C900CBЮ &#C200CD=&#BF00CE=&#BB00CF=")
        printColorln("&#FF00BA1&#FD00BB. &#FA00BCП&#F800BCр&#F600BDо&#F500BDв&#F300BEе&#F100BEс&#EF00BFт&#EE00BFи &#EA00C0б&#E800C1о&#E700C2й &#E300C3(&#E100C3в&#E000C4ы&#DE00C4б&#DC00C5р&#DA00C5а&#D900C6т&#D700C6ь &#D300C7б&#D200C8о&#D000C9й&#CE00C9ц&#CC00CAо&#CB00CAв &#C700CBв&#C500CCр&#C400CCу&#C200CDч&#C000CDн&#BE00CEу&#BD00CEю&#BB00CF)")
        printColorln("&#FF00BA2&#FC00BB. &#F700BDП&#F400BEо&#F100BEк&#EE00BFа&#EB00C0з&#E800C1а&#E600C2т&#E300C3ь &#DD00C5с&#DA00C5п&#D700C6и&#D500C7с&#D200C8о&#CF00C9к &#C900CBг&#C600CCе&#C400CCр&#C100CDо&#BE00CEе&#BB00CFв")
        printColorln("&#FF00BA3&#FA00BC. &#F000BFИ&#EC00C0с&#E700C2т&#E200C3о&#DD00C5р&#D800C6и&#D300C8я &#CA00CBб&#C500CCо&#C000CEё&#BB00CFв")
        printColorln("&#FF00BA0&#F500BD. &#E200C3В&#D800C6ы&#CE00C9х&#C500CCо&#BB00CFд")
        printColor("&#FF00BAВ&#FB00BBы&#F800BCб&#F400BDе&#F100BEр&#ED00C0и&#EA00C1т&#E600C2е &#DF00C4п&#DB00C5у&#D800C6н&#D400C7к&#D000C8т &#C900CBм&#C600CCе&#C200CDн&#BF00CEю&#BB00CF: ")

        when (readln().toIntOrNull() ?: -1) {
            1 -> {
                // Список для выбора строим по «шаблону» героев...
                val roster = createHeroes()
                val firstIndex = selectHero(roster, "Номер ПЕРВОГО бойца")
                val secondIndex = selectHero(roster, "Номер ВТОРОГО бойца", excludedIndex = firstIndex)

                // ...а для самого боя создаём свежих героев с полным HP.
                val fighters = createHeroes()
                battle.fight(fighters[firstIndex], fighters[secondIndex])
            }
            2 -> printRoster()
            3 -> printHistory(history)
            0 -> {
                printColorln("&#00FF4FВ&#00FD53ы&#00FC56х&#00FA5Aо&#00F85Eд &#00F565с &#00F16Cа&#00F070р&#00EE74е&#00EC77н&#00EA7Bы&#00E97F. &#00E586Д&#00E48Aо &#00E091н&#00DE95о&#00DD99в&#00DB9Cы&#00D9A0х &#00D6A7б&#00D4ABо&#00D2AFё&#00D1B2в&#00CFB6!")
                running = false
            }
            else -> printColorln("&#FF0000О&#FE0000ш&#FD0000и&#FC0100б&#FB0100к&#FA0100а&#F90100: &#F70100н&#F60200е&#F50200в&#F40200е&#F30200р&#F20200н&#F10200ы&#F00300й &#EE0300п&#ED0300у&#EC0300н&#EB0300к&#EA0400т &#E80400м&#E60400е&#E50400н&#E40400ю&#E30500. &#E10500П&#E00500о&#DF0500п&#DE0500р&#DD0600о&#DC0600б&#DB0600у&#DA0600й&#D90600т&#D80600е &#D60700е&#D50700щ&#D40700ё &#D20700р&#D10800а&#D00800з&#CF0800.")
        }
    }
}
