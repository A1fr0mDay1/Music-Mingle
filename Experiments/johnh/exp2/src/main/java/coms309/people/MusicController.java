package coms309.music;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;
import java.util.HashMap;

@RestController
public class MusicController {

    HashMap<String, Music> musicList = new HashMap<>();

    @GetMapping("/music")
    public HashMap<String, Music> getAllMusic() {
        return musicList;
    }

    @PostMapping("/music")
    public String createMusic(@RequestBody Music music) {
        System.out.println(music);
        musicList.put(music.getTitle(), music);
        return "New music " + music.getTitle() + " Saved";
    }

    @GetMapping("/music/find/title/{title}")
    public Music getMusicByTitle(@PathVariable String title) {
        return musicList.get(title);
    }

    @GetMapping("/music/find/artist/{artist}")
    public Music getMusicByArtist(@PathVariable String artist) {
        for (Map.Entry<String, Music> entry : musicList.entrySet()) {
            if (entry.getValue().getArtist().equals(artist)) {
                return entry.getValue();
            }
        }
        return null;
    }

    @PutMapping("/music/put/{title}")
    public Music updateMusic(@PathVariable String title, @RequestBody Music music) {
        musicList.replace(title, music);
        return musicList.get(title);
    }

    @DeleteMapping("/music/delete/{title}")
    public HashMap<String, Music> deleteMusic(@PathVariable String title) {
        musicList.remove(title);
        return musicList;
    }
}