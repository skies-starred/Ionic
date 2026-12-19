
package foo.starred.ionic.module.impl.general.fish.data.creatures

import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland

enum class AutoFishSeaCreatureData(
    val island: PresetSkyBlockIsland?,
    val entities: Set<AutoFishSeaCreatureEntity>
) {
    WATER(
        null,
        setOf(
            AutoFishSeaCreatureEntity("The Water Hydra has come to test your strength.", true),
            AutoFishSeaCreatureEntity("Is this even a fish? It's the Carrot King!"),
            AutoFishSeaCreatureEntity("A Squid appeared."),
            AutoFishSeaCreatureEntity("You caught a Sea Walker."),
            AutoFishSeaCreatureEntity("It looks like you've disrupted the Sea Witch's brewing session. Watch out, she's furious!"),
            AutoFishSeaCreatureEntity("You reeled in a Sea Archer."),
            AutoFishSeaCreatureEntity("The Rider of the Deep has emerged."),
            AutoFishSeaCreatureEntity("Huh? A Catfish!"),
            AutoFishSeaCreatureEntity("Gross! A Sea Leech!"),
            AutoFishSeaCreatureEntity("You've discovered a Guardian Defender of the sea."),
            AutoFishSeaCreatureEntity("You have awoken the Deep Sea Protector, prepare for a battle!"),
            AutoFishSeaCreatureEntity("Your Chumcap Bucket trembles, it's an Agarimoo.")
        )
    ),
    WATER_HOTSPOTS(
        null,
        setOf(
            AutoFishSeaCreatureEntity("You get an inkling that you've caught... an Inkling!"),
            AutoFishSeaCreatureEntity("A majestic creature rises from the water. It's a Manta Ray."),
            AutoFishSeaCreatureEntity("Is it a frog? Is it a man? Well, yes, sorta, IT'S FROG MAN!!!!!!"),
            AutoFishSeaCreatureEntity("A Snapping Turtle is coming your way, and it's ANGRY!"),
            AutoFishSeaCreatureEntity("A garish set of tentacles arise. It's a Blue Ringed Octopus!", true),
            AutoFishSeaCreatureEntity("The water bubbles and froths. A massive form emerges- you have disturbed the Wiki Tiki! You shall pay the price.", true)
        )
    ),
    FISHING_FESTIVAL(
        null,
        setOf(
            AutoFishSeaCreatureEntity("Hide no longer, a Great White Shark has tracked your scent and thirsts for your blood!", true),
            AutoFishSeaCreatureEntity("A tiny fin emerges from the water, you've caught a Nurse Shark."),
            AutoFishSeaCreatureEntity("You spot a fin as blue as the water it came from, it's a Blue Shark."),
            AutoFishSeaCreatureEntity("A striped beast bounds from the depths, the wild Tiger Shark!")
        )
    ),
    WINTER(
        PresetSkyBlockIsland.JERRYS_WORKSHOP,
        setOf(
            AutoFishSeaCreatureEntity("What is this creature!?"),
            AutoFishSeaCreatureEntity("A Reindrake forms from the depths.", true),
            AutoFishSeaCreatureEntity("You found a forgotten Nutcracker laying beneath the ice.", true),
            AutoFishSeaCreatureEntity("Frozen Steve fell into the pond long ago, never to resurface...until now!"),
            AutoFishSeaCreatureEntity("It's a snowman! He looks harmless."),
            AutoFishSeaCreatureEntity("The Grinch stole Jerry's Gifts...get them back!")
        )
    ),
    SPOOKY(
        null,
        setOf(
            AutoFishSeaCreatureEntity("The spirit of a long lost Phantom Fisher has come to haunt you.", true),
            AutoFishSeaCreatureEntity("This can't be! The manifestation of death himself!", true),
            AutoFishSeaCreatureEntity("Phew! It's only a Scarecrow."),
            AutoFishSeaCreatureEntity("You hear trotting from beneath the waves, you caught a Nightmare."),
            AutoFishSeaCreatureEntity("It must be a full moon, a Werewolf appears."),
            AutoFishSeaCreatureEntity("Watch out! It's Jumpin' Jack.")
        )
    ),
    CRIMSON_ISLE(
        PresetSkyBlockIsland.CRIMSON_ISLE,
        setOf(
            AutoFishSeaCreatureEntity("Smells of burning. Must be a Fried Chicken."),
            AutoFishSeaCreatureEntity("Trouble's brewing, it's a Fireproof Witch!"),
            AutoFishSeaCreatureEntity("From beneath the lava appears a Magma Slug."),
            AutoFishSeaCreatureEntity("You hear a faint Moo from the lava... A Moogma appears."),
            AutoFishSeaCreatureEntity("A small but fearsome Lava Leech emerges."),
            AutoFishSeaCreatureEntity("You feel the heat radiating as a Pyroclastic Worm surfaces."),
            AutoFishSeaCreatureEntity("A Lava Flame flies out from beneath the lava."),
            AutoFishSeaCreatureEntity("A Fire Eel slithers out from the depths."),
            AutoFishSeaCreatureEntity("Taurus and his steed emerge."),
            AutoFishSeaCreatureEntity("You feel a burning sensation as you reel in a Volcanic Snail!"),
            AutoFishSeaCreatureEntity("A Magma Pillar rises from the lava.", true),
            AutoFishSeaCreatureEntity("A Fiery Scuttler inconspicuously waddles up to you, friends in tow.", true),
            AutoFishSeaCreatureEntity("You hear a massive rumble as Thunder emerges.", true),
            AutoFishSeaCreatureEntity("You have angered a legendary creature... Lord Jawbus has arrived.", true),
            AutoFishSeaCreatureEntity("WOAH! A Plhlegblast appeared.", true),
            AutoFishSeaCreatureEntity("The sky darkens and the air thickens. The end times are upon us: Ragnarok is here.", true)
        )
    ),
    OASIS(
        PresetSkyBlockIsland.THE_BARN,
        setOf(
            AutoFishSeaCreatureEntity("An Oasis Rabbit appears from the water."),
            AutoFishSeaCreatureEntity("An Oasis Sheep appears from the water.")
        )
    ),
    CRYSTAL_HOLLOWS(
        PresetSkyBlockIsland.CRYSTAL_HOLLOWS,
        setOf(
            AutoFishSeaCreatureEntity("An Abyssal Miner breaks out of the water!"),
            AutoFishSeaCreatureEntity("A Water Worm surfaces!"),
            AutoFishSeaCreatureEntity("A Poisoned Water Worm surfaces!"),
            AutoFishSeaCreatureEntity("A Flaming Worm surfaces from the depths!"),
            AutoFishSeaCreatureEntity("A Lava Blaze has surfaced from the depths!"),
            AutoFishSeaCreatureEntity("A Lava Pigman arose from the depths!")
        )
    ),
    ABANDONED_QUARRY(
        PresetSkyBlockIsland.DWARVEN_MINES,
        setOf(
            AutoFishSeaCreatureEntity("A leech of the mines surfaces... you've caught a Mithril Grubber."),
            AutoFishSeaCreatureEntity("A leech of the mines surfaces... you've caught a Medium Mithril Grubber."),
            AutoFishSeaCreatureEntity("A leech of the mines surfaces... you've caught a Large Mithril Grubber."),
            AutoFishSeaCreatureEntity("A leech of the mines surfaces... you've caught a Bloated Mithril Grubber.")
        )
    ),
    BACKWATER_BAYOU(
        PresetSkyBlockIsland.BACKWATER_BAYOU,
        setOf(
            AutoFishSeaCreatureEntity("The Trash Gobbler is hungry for you!"),
            AutoFishSeaCreatureEntity("A Dumpster Diver has emerged from the swamp!"),
            AutoFishSeaCreatureEntity("The desolate wail of a Banshee breaks the silence."),
            AutoFishSeaCreatureEntity("A swampy mass of slime emerges, the Bayou Sludge!"),
            AutoFishSeaCreatureEntity("A long snout breaks the surface of the water. It's an Alligator!", true),
            AutoFishSeaCreatureEntity("A massive Titanoboa surfaces. Its body stretches as far as the eye can see.", true)
        )
    ),
    MOONGLADE_MARSH(
        PresetSkyBlockIsland.GALATEA,
        setOf(
            AutoFishSeaCreatureEntity("You've caused a disturbance in the loch. Could it be... Nessie?", true),
            AutoFishSeaCreatureEntity("The Loch Emperor arises from the depths.", true),
            AutoFishSeaCreatureEntity("A gang of Liltads!"),
            AutoFishSeaCreatureEntity("You've hooked an Ent, as ancient as the forest itself."),
            AutoFishSeaCreatureEntity("Look! A Wetwing emerges!"),
            AutoFishSeaCreatureEntity("You caught a Stridersurfer."),
            AutoFishSeaCreatureEntity("You've hooked a Bogged!")
        )
    ),
    LOTUS_ATOLL(
        PresetSkyBlockIsland.LOTUS_ATOLL,
        setOf(
            AutoFishSeaCreatureEntity("An inquisitive Atoll Croaker takes the bait!"),
            AutoFishSeaCreatureEntity("A Lotus Guardian emerges, ready to protect the Atoll."),
            AutoFishSeaCreatureEntity("A Drowned Captain takes hold of your bobber!"),
            AutoFishSeaCreatureEntity("What even is that?! A... gorF?"),
            AutoFishSeaCreatureEntity("A Puddle Jumper is preparing for liftoff—cast your rod into it and hold on tight!"),
            AutoFishSeaCreatureEntity("Bow down before the Frog Prince... or pay the hefty price!", true)
        )
    ),
    TORRHUS_CANYON(
        PresetSkyBlockIsland.TORRHUS_CANYON,
        setOf(
            AutoFishSeaCreatureEntity("A Haggard stumbles to the shore, ready for a fight!"),
            AutoFishSeaCreatureEntity("A Brineling interrupts you with a stream of bubbles!"),
            AutoFishSeaCreatureEntity("A Sprawl emerges from the blue, and it's looking for you!"),
            AutoFishSeaCreatureEntity("The laughter of a Torrid echoes through the air."),
            AutoFishSeaCreatureEntity("Something zips through the air - it's a Silkbreeze!", true),
            AutoFishSeaCreatureEntity("A Giant Isopod was dredged up from the depths!", true)
        )
    );

    companion object {
        private val island = entries.filter { it.island != null }
        private val global = entries.filter { it.island == null }

        fun find(message: String): Pair<AutoFishSeaCreatureData, AutoFishSeaCreatureEntity>? {
            for (data in island) {
                if (data.island?.active != true) continue

                for (mob in data.entities) {
                    if (mob.message != message) continue

                    return data to mob
                }
            }

            for (data in global) {
                for (mob in data.entities) {
                    if (mob.message != message) continue

                    return data to mob
                }
            }

            return null
        }
    }
}
