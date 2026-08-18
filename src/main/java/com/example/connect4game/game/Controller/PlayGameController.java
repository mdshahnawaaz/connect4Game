package com.example.connect4game.game.Controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.connect4game.game.Model.Game;
import com.example.connect4game.game.Model.NewGame;
import com.example.connect4game.game.Service.PlayGame;

@RestController
public class PlayGameController {

    public PlayGame  playGameService;

    public PlayGameController(PlayGame playGameService) {
        this.playGameService = playGameService;
    }

    @GetMapping("/startGame")
    ResponseEntity<?> startGame(){
        NewGame newGame = new NewGame(0, 0, 0);
        newGame.setGameId((int) (Math.random() * 1000));
        newGame.setUserid1(1);
        newGame.setUserid2(2);
        playGameService.startGame(newGame.getGameId());
        return ResponseEntity.ok(newGame);
    }

    @PostMapping("/playGame")
    ResponseEntity<?> playGame(@RequestBody Game game) {
        return ResponseEntity.ok(playGameService.play(game));
    }

    @GetMapping("/gameData")
    ResponseEntity<?> gameData(@RequestParam int gameId) {
        var gameState = playGameService.getState(gameId);
        if (gameState == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(gameState);
    }

    @ExceptionHandler({ IllegalArgumentException.class, IllegalStateException.class })
    ResponseEntity<?> handleBadRequest(RuntimeException exception) {
        Map<String, String> error = new HashMap<>();
        error.put("error", exception.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
     
}
