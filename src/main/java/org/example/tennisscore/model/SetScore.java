package org.example.tennisscore.model;

import java.util.HashMap;
import java.util.Map;

public class SetScore {

    Map<Side, GameScore> gamesSets = new HashMap<>();
    Map<Side, TimeBreakScore> timeBreakSets = new HashMap<>();
}
