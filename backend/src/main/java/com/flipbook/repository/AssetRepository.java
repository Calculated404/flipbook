package com.flipbook.repository;

import com.flipbook.model.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long> {
    List<Asset> findByJobIdAndAssetTypeOrderBySequenceNumber(Long jobId, Asset.AssetType assetType);
    Optional<Asset> findByJobIdAndAssetType(Long jobId, Asset.AssetType assetType);
    List<Asset> findByJobId(Long jobId);
}
