package com.rux.wordle.resources;

import com.rux.wordle.services.WordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/wordle")
public class WordleResource {

    @Autowired
    private WordService wordService;

    @PostMapping("/guess")
    @ResponseBody
    public ResponseEntity<String> makeGuess(@RequestBody String guess) {
        return ResponseEntity.ok(WordService.checkGuess(guess));
    }

}
