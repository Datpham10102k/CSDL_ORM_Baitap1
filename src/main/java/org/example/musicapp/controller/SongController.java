package org.example.musicapp.controller;

import org.example.musicapp.model.Song;
import org.example.musicapp.service.ISongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Controller
@RequestMapping("/songs")
public class SongController {

    private final String UPLOAD_DIR = "C:/music/";

    @Autowired
    private ISongService songService;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("songs", songService.findAll());
        return "index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("song", new Song());
        return "create";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute Song song,
                         @RequestParam("file") MultipartFile file) throws IOException {

        if (!file.isEmpty()) {
            String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
            String newName = UUID.randomUUID() + ext;
            Path path = Paths.get(UPLOAD_DIR + newName);
            Files.write(path, file.getBytes());
            song.setFilePath(newName);
        }

        songService.save(song);
        return "redirect:/songs";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("song", songService.findById(id));
        return "update";
    }

    @PostMapping("/edit")
    public String edit(@ModelAttribute Song song,
                       @RequestParam(value = "file", required = false) MultipartFile file)
            throws IOException {

        if (file != null && !file.isEmpty()) {
            String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
            String newName = UUID.randomUUID() + ext;
            Files.write(Paths.get(UPLOAD_DIR + newName), file.getBytes());
            song.setFilePath(newName);
        }

        songService.update(song);
        return "redirect:/songs";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        model.addAttribute("song", songService.findById(id));
        return "view";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        songService.delete(id);
        return "redirect:/songs";
    }
}