package PaooGame.core.state;

import java.util.Map;

import PaooGame.core.Game;
import PaooGame.core.GameState;
import PaooGame.graphics.Assets;

/**
 * @brief Descrie rolul clasei StoryCatalog in arhitectura jocului
 */
public final class StoryCatalog {
    private StoryCatalog() {}

    private static final String[] LEVEL_1 = {
            "Once upon a time, there was a captain named Silas Thorne, who set sail across the great Lost Seas with his crew, in search of an adventure unlike any other.",
            "But the sea, wild and untamed, raised a terrible storm. The waves struck the ship, the wind tore its sails, and the crew was scattered across unknown islands.",
            "Silas woke up on the first shore, beside the remains of his ship. Yet he was not entirely alone; somewhere on the same island, the crew's carpenter had also arrived, the only one who could repair the vessel.",
            "To continue his journey, the captain must find the carpenter and gather wood and rope."
    };

    private static final String[] LEVEL_2 = {
            "With the carpenter's help, the ship was raised upon the waves once more, and Silas sailed farther into the Lost Seas.",
            "But the sea carried them toward a frozen land, where the wind cut like a blade and the snow hid the tracks of the lost.",
            "On that island were two of his crewmates: the cook and the doctor.",
            "Silas must find them before the frost swallows them whole, for only together can they cross the next island and reach their final destination."
    };

    private static final String[] LEVEL_3 = {
            "After the crew was reunited, Silas and his companions decided not to turn back. If they had made it this far, they would cross every island of the Lost Seas in search of the great treasure.",
            "Their journey led them to an island consumed by fire, where lava flowed between the rocks and the ground itself seemed to burn without end.",
            "To move forward, the captain must find the key and face the dangers of the fire island."
    };

    private static final String[] LEVEL_4 = {
            "After finding the key on Ember Forge, Silas opened the way to the final island of the Lost Seas.",
            "There, among the mist and fallen walls, stood the ruins of an ancient castle, said to hide the great treasure.",
            "But the treasure did not wait in silence. Beyond the cold stones and forgotten halls, a fierce battle awaited anyone who dared to come closer.",
            "To protect his crew, Silas decided to go alone. With his sword ready, the captain stepped toward his final trial."
    };

    private static final String[] ENDING = {
            "With the great treasure in his hands, Silas returned to the shore, where his crew was waiting with hope.",
            "His companions rejoiced at his return, knowing that the danger had passed and their long trial had finally come to an end.",
            "Together, they raised the sails and set course for home, leaving behind the untamed waters of the Lost Seas.",
            "From that day on, their names lived on in legend. Silas Thorne and his crew were remembered as the only sailors who crossed the Lost Seas, faced its dangerous islands, and returned with the great treasure.",
            "Their journey began among the remains of a broken ship, but it ended in glory."
    };

    public static void register(Game game, Map<GameState, State> states) {
        states.put(GameState.STORY_LEVEL_1, new StoryState(game, Assets.storyLevel1, "FIRST LANDFALL", LEVEL_1, () -> game.startLevel(1), 180, 543, 110, 580, 1070, 28, 850, 640, false));
        states.put(GameState.STORY_LEVEL_2, new StoryState(game, Assets.storyLevel2, "FROSTBITE ISLE", LEVEL_2, () -> game.startLevel(2), 190, 508, 140, 545, 760, 28, 795, 608, false));
        states.put(GameState.STORY_LEVEL_3, new StoryState(game, Assets.storyLevel3, "EMBER FORGE", LEVEL_3, () -> game.startLevel(3), 220, 533, 165, 570, 760, 27, 815, 635, false));
        states.put(GameState.STORY_LEVEL_4, new StoryState(game, Assets.storyLevel4, "RUINED CASTLE", LEVEL_4, () -> game.startLevel(4), 245, 545, 160, 585, 760, 27, 825, 655, false));
        states.put(GameState.STORY_ENDING, new StoryState(game, Assets.storyEnding, "RETURN IN GLORY", ENDING, () -> game.setGameState(GameState.MAIN_MENU), 235, 525, 175, 565, 760, 27, 800, 668, true));
    }
}
