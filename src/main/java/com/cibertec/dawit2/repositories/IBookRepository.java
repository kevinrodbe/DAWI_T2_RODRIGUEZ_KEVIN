package com.cibertec.dawit2.repositories;

import com.cibertec.dawit2.entity.BookEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IBookRepository extends JpaRepository<BookEntity, Long> {

    @Query("select count(b) > 0 from BookEntity b where b.isbn = :isbn")
    boolean existsByIsbn(@Param("isbn") String isbn);

    @Query("select count(b) > 0 from BookEntity b where b.isbn = :isbn and b.id <> :id")
    boolean existsByIsbnAndOtherId(@Param("isbn") String isbn, @Param("id") Long id);
}
