package com.du.quiz02.controller;

import com.du.quiz02.entity.Movie;
import com.du.quiz02.repository.MovieRepository;
import com.du.quiz02.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/movies")
public class MovieController {

    private final MovieRepository movieRepository;
    private final MovieService movieService;

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        List<Movie> movies = (keyword != null && !keyword.isEmpty())
                ? movieRepository.findByTitleOrGenre(keyword)
                : movieRepository.findAll();
        model.addAttribute("movies", movies);
        return "movie_list";
    }

    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("movie", new Movie());
        return "movie_form";
    }

    @PostMapping
    public String createMovie(@ModelAttribute Movie movie,
                              @RequestParam("files") MultipartFile[] files) {
        movieService.createMovie(movie, files);
        return "redirect:/movies";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid movie ID"));
        model.addAttribute("movie", movie);
        return "movie_detail";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, Model model) {
        movieRepository.deleteById(id);
        return "redirect:/movies";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid movie ID: " + id));
        model.addAttribute("movie", movie);
        return "movie_edit_form"; // 수정 화면 템플릿 (아래에서 생성)
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @ModelAttribute Movie updatedMovie,
                         @RequestParam(value = "files", required = false) MultipartFile[] files) {

        movieService.updateMovie(id, updatedMovie, files); // 서비스에서 수정 처리
        return "redirect:/movies/" + id;
    }


}