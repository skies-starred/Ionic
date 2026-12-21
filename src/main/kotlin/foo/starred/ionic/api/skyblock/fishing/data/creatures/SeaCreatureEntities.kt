package foo.starred.ionic.api.skyblock.fishing.data.creatures

import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland

enum class SeaCreatureEntities(
    val island: PresetSkyBlockIsland?,
    val entities: Set<SeaCreatureEntity>
) {
    WATER(
        null,
        setOf(
            SeaCreatureEntity("The Water Hydra has come to test your strength.", true),
            SeaCreatureEntity("Is this even a fish? It's the Carrot King!"),
            SeaCreatureEntity("A Squid appeared."),
            SeaCreatureEntity("You caught a Sea Walker."),
            SeaCreatureEntity("It looks like you've disrupted the Sea Witch's brewing session. Watch out, she's furious!"),
            SeaCreatureEntity("You reeled in a Sea Archer."),
            SeaCreatureEntity("The Rider of the Deep has emerged."),
            SeaCreatureEntity("Huh? A Catfish!"),
            SeaCreatureEntity("Gross! A Sea Leech!"),
            SeaCreatureEntity("You've discovered a Guardian Defender of the sea."),
            SeaCreatureEntity("You have awoken the Deep Sea Protector, prepare for a battle!"),
            SeaCreatureEntity("Your Chumcap Bucket trembles, it's an Agarimoo.")
        )
    ),
    WATER_HOTSPOTS(
        null,
        setOf(
            SeaCreatureEntity("You get an inkling that you've caught... an Inkling!"),
            SeaCreatureEntity("A majestic creature rises from the water. It's a Manta Ray."),
            SeaCreatureEntity("Is it a frog? Is it a man? Well, yes, sorta, IT'S FROG MAN!!!!!!"),
            SeaCreatureEntity("A Snapping Turtle is coming your way, and it's ANGRY!"),
            SeaCreatureEntity("A garish set of tentacles arise. It's a Blue Ringed Octopus!", true),
            SeaCreatureEntity("The water bubbles and froths. A massive form emerges- you have disturbed the Wiki Tiki! You shall pay the price.", true)
        )
    ),
    FISHING_FESTIVAL(
        null,
        setOf(
            SeaCreatureEntity("Hide no longer, a Great White Shark has tracked your scent and thirsts for your blood!", true),
            SeaCreatureEntity("A tiny fin emerges from the water, you've caught a Nurse Shark."),
            SeaCreatureEntity("You spot a fin as blue as the water it came from, it's a Blue Shark."),
            SeaCreatureEntity("A striped beast bounds from the depths, the wild Tiger Shark!")
        )
    ),
    WINTER(
        PresetSkyBlockIsland.JERRYS_WORKSHOP,
        setOf(
            SeaCreatureEntity("What is this creature!?"),
            SeaCreatureEntity("A Reindrake forms from the depths.", true),
            SeaCreatureEntity("You found a forgotten Nutcracker laying beneath the ice.", true),
            SeaCreatureEntity("Frozen Steve fell into the pond long ago, never to resurface...until now!"),
            SeaCreatureEntity("It's a snowman! He looks harmless."),
            SeaCreatureEntity("The Grinch stole Jerry's Gifts...get them back!")
        )
    ),
    SPOOKY(
        null,
        setOf(
            SeaCreatureEntity("The spirit of a long lost Phantom Fisher has come to haunt you.", true),
            SeaCreatureEntity("This can't be! The manifestation of death himself!", true),
            SeaCreatureEntity("Phew! It's only a Scarecrow."),
            SeaCreatureEntity("You hear trotting from beneath the waves, you caught a Nightmare."),
            SeaCreatureEntity("It must be a full moon, a Werewolf appears."),
            SeaCreatureEntity("Watch out! It's Jumpin' Jack.")
        )
    ),
    CRIMSON_ISLE(
        PresetSkyBlockIsland.CRIMSON_ISLE,
        setOf(
            SeaCreatureEntity("Smells of burning. Must be a Fried Chicken."),
            SeaCreatureEntity("Trouble's brewing, it's a Fireproof Witch!"),
            SeaCreatureEntity("From beneath the lava appears a Magma Slug."),
            SeaCreatureEntity("You hear a faint Moo from the lava... A Moogma appears."),
            SeaCreatureEntity("A small but fearsome Lava Leech emerges."),
            SeaCreatureEntity("You feel the heat radiating as a Pyroclastic Worm surfaces."),
            SeaCreatureEntity("A Lava Flame flies out from beneath the lava."),
            SeaCreatureEntity("A Fire Eel slithers out from the depths."),
            SeaCreatureEntity("Taurus and his steed emerge."),
            SeaCreatureEntity("You feel a burning sensation as you reel in a Volcanic Snail!"),
            SeaCreatureEntity("A Magma Pillar rises from the lava.", true),
            SeaCreatureEntity("A Fiery Scuttler inconspicuously waddles up to you, friends in tow.", true),
            SeaCreatureEntity("You hear a massive rumble as Thunder emerges.", true),
            SeaCreatureEntity("You have angered a legendary creature... Lord Jawbus has arrived.", true),
            SeaCreatureEntity("WOAH! A Plhlegblast appeared.", true),
            SeaCreatureEntity("The sky darkens and the air thickens. The end times are upon us: Ragnarok is here.", true)
        )
    ),
    OASIS(
        PresetSkyBlockIsland.THE_BARN,
        setOf(
            SeaCreatureEntity("An Oasis Rabbit appears from the water."),
            SeaCreatureEntity("An Oasis Sheep appears from the water.")
        )
    ),
    CRYSTAL_HOLLOWS(
        PresetSkyBlockIsland.CRYSTAL_HOLLOWS,
        setOf(
            SeaCreatureEntity("An Abyssal Miner breaks out of the water!"),
            SeaCreatureEntity("A Water Worm surfaces!"),
            SeaCreatureEntity("A Poisoned Water Worm surfaces!"),
            SeaCreatureEntity("A Flaming Worm surfaces from the depths!"),
            SeaCreatureEntity("A Lava Blaze has surfaced from the depths!"),
            SeaCreatureEntity("A Lava Pigman arose from the depths!")
        )
    ),
    ABANDONED_QUARRY(
        PresetSkyBlockIsland.DWARVEN_MINES,
        setOf(
            SeaCreatureEntity("A leech of the mines surfaces... you've caught a Mithril Grubber."),
            SeaCreatureEntity("A leech of the mines surfaces... you've caught a Medium Mithril Grubber."),
            SeaCreatureEntity("A leech of the mines surfaces... you've caught a Large Mithril Grubber."),
            SeaCreatureEntity("A leech of the mines surfaces... you've caught a Bloated Mithril Grubber.")
        )
    ),
    BACKWATER_BAYOU(
        PresetSkyBlockIsland.BACKWATER_BAYOU,
        setOf(
            SeaCreatureEntity("The Trash Gobbler is hungry for you!"),
            SeaCreatureEntity("A Dumpster Diver has emerged from the swamp!"),
            SeaCreatureEntity("The desolate wail of a Banshee breaks the silence."),
            SeaCreatureEntity("A swampy mass of slime emerges, the Bayou Sludge!"),
            SeaCreatureEntity("A long snout breaks the surface of the water. It's an Alligator!", true),
            SeaCreatureEntity("A massive Titanoboa surfaces. Its body stretches as far as the eye can see.", true)
        )
    ),
    MOONGLADE_MARSH(
        PresetSkyBlockIsland.GALATEA,
        setOf(
            SeaCreatureEntity("You've caused a disturbance in the loch. Could it be... Nessie?", true),
            SeaCreatureEntity("The Loch Emperor arises from the depths.", true),
            SeaCreatureEntity("A gang of Liltads!"),
            SeaCreatureEntity("You've hooked an Ent, as ancient as the forest itself."),
            SeaCreatureEntity("Look! A Wetwing emerges!"),
            SeaCreatureEntity("You caught a Stridersurfer."),
            SeaCreatureEntity("You've hooked a Bogged!")
        )
    ),
    LOTUS_ATOLL(
        PresetSkyBlockIsland.LOTUS_ATOLL,
        setOf(
            SeaCreatureEntity("An inquisitive Atoll Croaker takes the bait!"),
            SeaCreatureEntity("A Lotus Guardian emerges, ready to protect the Atoll."),
            SeaCreatureEntity("A Drowned Captain takes hold of your bobber!"),
            SeaCreatureEntity("What even is that?! A... gorF?"),
            SeaCreatureEntity("A Puddle Jumper is preparing for liftoff—cast your rod into it and hold on tight!"),
            SeaCreatureEntity("Bow down before the Frog Prince... or pay the hefty price!", true)
        )
    ),
    TORRHUS_CANYON(
        PresetSkyBlockIsland.TORRHUS_CANYON,
        setOf(
            SeaCreatureEntity("A Haggard stumbles to the shore, ready for a fight!"),
            SeaCreatureEntity("A Brineling interrupts you with a stream of bubbles!"),
            SeaCreatureEntity("A Sprawl emerges from the blue, and it's looking for you!"),
            SeaCreatureEntity("The laughter of a Torrid echoes through the air."),
            SeaCreatureEntity("Something zips through the air - it's a Silkbreeze!", true),
            SeaCreatureEntity("A Giant Isopod was dredged up from the depths!", true)
        )
    );

    companion object {
        private val island = entries.filter { it.island != null }
        private val global = entries.filter { it.island == null }

        fun find(message: String): Pair<SeaCreatureEntities, SeaCreatureEntity>? {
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
