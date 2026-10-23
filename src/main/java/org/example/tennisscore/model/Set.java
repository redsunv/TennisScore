package org.example.tennisscore.model;

import java.util.HashMap;
import java.util.Map;

public class Set {

    Map<Side, GameScore> gamesSets = new HashMap<>();
    Map<Side, TimeBreakScore> timeBreakSets = new HashMap<>();
}
