package ru.rksp.kulagin.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rksp.kulagin.entity.RawEvent;

@Repository
public interface RawEventRepository extends JpaRepository<RawEvent, Long> {
}
