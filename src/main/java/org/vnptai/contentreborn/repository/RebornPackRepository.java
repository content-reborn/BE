package org.vnptai.contentreborn.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vnptai.contentreborn.entity.PackStatus;
import org.vnptai.contentreborn.entity.RebornPack;

import java.util.List;

@Repository
public interface RebornPackRepository extends JpaRepository<RebornPack, String> {

    List<RebornPack> findAllByOrderByUpdatedAtDesc();

    List<RebornPack> findByStatusOrderByUpdatedAtDesc(PackStatus status);

    long countByStatus(PackStatus status);

    List<RebornPack> findByContentId(String contentId);
}

