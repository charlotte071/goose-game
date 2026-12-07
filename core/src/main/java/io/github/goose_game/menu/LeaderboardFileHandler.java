package io.github.goose_game.menu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

public class LeaderboardFileHandler {
    private FileHandle leaderboardFile = Gdx.files.local("leaderboard.txt");
    private String[] defaultLeaderboard = {"Default Name","0","0","0","0","0","0","0","0","0","0"};

    /**
     * @return returns the current leaderboard from leaderboard.txt as a String Array.
     */
    public String[] getLeaderboard(){
        String[] leaderboardOutput = defaultLeaderboard.clone();
        try{
            String text = leaderboardFile.readString();
            leaderboardOutput = text.split("\n");
        } catch (Exception e){
            setLeaderboard(defaultLeaderboard.clone());
            return defaultLeaderboard;
        }
        if (leaderboardOutput.length != 11){
            setLeaderboard(defaultLeaderboard.clone());
            return defaultLeaderboard;
        }
        return leaderboardOutput;
    }

    /**
     * @param leaderboardInput String Array of the leaderboard to be written to leaderboard.txt
     * @return true if leaderboard successfully rewritten,
     *         false if an exception has been raised and default values writen.
     */
    public boolean setLeaderboard(String[] leaderboardInput){
        try{
            leaderboardFile.writeString(leaderboardInput[0]+"\n", false);
            for (int index = 1; index < 11; index++){
                leaderboardFile.writeString(leaderboardInput[index]+"\n", true);
            }
        } catch (Exception e){
            setLeaderboard(defaultLeaderboard.clone());
            return false;
        }
        return true;
    }

    /**Adds a new score to the leaderboard and moves any other scores down, if necersary.
     * @param name name of the person who achieved the score.
     * @param score value of the score achived.
     * @param position current position to check.
     * @return a String Array of the new leaderboard.
     */
    public String[] addScore(String name, int score,int position){
        String[] leaderboard = getLeaderboard();
        try{
        if (position < 6 && score > Integer.parseInt(leaderboard[position*2])){
            leaderboard = addScore(leaderboard[position*2 - 1], Integer.parseInt(leaderboard[position*2]), position+1);
            leaderboard[position*2 - 1] = name;
            leaderboard[position*2] = Integer.toString(score);
        } else if (position < 5){
            leaderboard = addScore(name, score, position+1);
        }
        //Reset leaderboard.txt to default values if exception raised.
        }catch(Exception e){
            setLeaderboard(defaultLeaderboard.clone());
            return defaultLeaderboard;
        }
        return leaderboard;
    }
}
