package com.du.quiz02.service;

import com.du.quiz02.entity.Movie;
import com.du.quiz02.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;

    @Value("${upload.path}")
    private String uploadPath;

    public void createMovie(Movie movie, MultipartFile[] files) {
        // 이미지 파일이 있다면 저장 처리
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                try {
                    String originalFilename = file.getOriginalFilename();
                    String uuid = UUID.randomUUID().toString();
                    String newFilename = uuid + "_" + originalFilename;

                    File uploadDir = new File(uploadPath);
                    if (!uploadDir.exists()) {
                        uploadDir.mkdirs();
                    }

                    File destFile = new File(uploadDir, newFilename);
                    file.transferTo(destFile);

                    // 현재 구조에서는 마지막 파일의 경로만 저장됨
                    movie.setFilePath("/uploads/" + newFilename);

                } catch (IOException e) {
                    throw new RuntimeException("파일 업로드 실패: " + e.getMessage());
                }
            }
        }

        // DB 저장
        movieRepository.save(movie);
    }

    public void updateMovie(Long id, Movie updatedMovie, MultipartFile[] files) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid movie ID: " + id));

        movie.setTitle(updatedMovie.getTitle());
        movie.setGenre(updatedMovie.getGenre());
        movie.setContent(updatedMovie.getContent());

        // 이미지 변경 요청이 있는 경우에만 처리
        if (files != null && files.length > 0 && !files[0].isEmpty()) {
            // 기존 파일 삭제 또는 덮어쓰기 로직이 있다면 여기에 추가
            String newFilePath = saveFilesAndGetPath(files); // 구현된 파일 저장 메서드 사용
            movie.setFilePath(newFilePath);
        }

        movieRepository.save(movie);
    }

    private String saveFilesAndGetPath(MultipartFile[] files) {
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                try {
                    String originalFilename = file.getOriginalFilename();
                    String uuid = UUID.randomUUID().toString();
                    String newFilename = uuid + "_" + originalFilename;

                    File uploadDir = new File(uploadPath);
                    if (!uploadDir.exists()) {
                        uploadDir.mkdirs();
                    }

                    File destFile = new File(uploadDir, newFilename);
                    file.transferTo(destFile);

                    // 파일이 여러 개여도 첫 번째만 저장 (하나만 사용하는 경우)
                    return "/uploads/" + newFilename;

                } catch (IOException e) {
                    throw new RuntimeException("파일 업로드 실패: " + e.getMessage());
                }
            }
        }
        return null; // 모든 파일이 비어있으면 null 반환
    }

}
