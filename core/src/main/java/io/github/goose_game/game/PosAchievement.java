package io.github.goose_game.game;

public class PosAchievement extends Achievment {
    public PosAchievement(){
        super("achivementName", 0);
    }

    @Override 
    public boolean checkForCompletion(){
        return false;
    }

}
