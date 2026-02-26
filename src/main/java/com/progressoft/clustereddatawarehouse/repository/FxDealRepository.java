package com.progressoft.clustereddatawarehouse.repository;

import com.progressoft.clustereddatawarehouse.entity.FxDeal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FxDealRepository extends JpaRepository<FxDeal, String> {
}
