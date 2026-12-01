package io.github.goose_game.game;

public class NegAchivement extends Achievment {
    public NegAchivement(){
        super("achivementName", 0);
    }

    @Override 
    public boolean checkForCompletion(){
        return false;
    }
}
