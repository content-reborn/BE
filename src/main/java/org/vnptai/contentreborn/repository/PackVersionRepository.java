package org.vnptai.contentreborn.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vnptai.contentreborn.entity.PackVersion;

@Repository
public interface PackVersionRepository extends JpaRepository<PackVersion, String> {
}

