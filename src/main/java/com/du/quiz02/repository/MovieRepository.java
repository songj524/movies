package com.du.quiz02.repository;

import com.du.quiz02.entity.Movie;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie,Long> {
    List<Movie> findByGenre(String genre);

    @Query("select m from Movie m where m.title LIKE %:keyword% OR m.genre LIKE %:keyword%")
    List<Movie> findByTitleOrGenre(@Param("keyword") String keyword);
}
