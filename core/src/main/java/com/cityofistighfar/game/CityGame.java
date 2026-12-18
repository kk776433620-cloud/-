package com.cityofistighfar.game;

import com.badlogic.gdx.Game;

public class CityGame extends Game {
    @Override public void create() {
        setScreen(new CityScreen(this));
    }
}
