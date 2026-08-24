package com.trs.repository;

import com.trs.entity.DataSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 数据源数据访问层
 *
 * @author czh
 * @since 2026-08-24
 */
@Repository
public interface DataSourceRepository extends JpaRepository<DataSource, Long> {

    boolean existsByName(String name);

    Optional<DataSource> findByName(String name);
}
