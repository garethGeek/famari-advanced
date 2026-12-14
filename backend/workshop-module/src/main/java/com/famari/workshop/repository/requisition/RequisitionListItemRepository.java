package com.famari.workshop.repository.requisition;

import com.famari.workshop.entity.requisition.RequisitionListItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public interface RequisitionListItemRepository extends JpaRepository<RequisitionListItem, Long>, JpaSpecificationExecutor<RequisitionListItem> {

    /** Items of several requisitions in one query (approval queues). */
    List<RequisitionListItem> findByRequisitionListIdInOrderByIdAsc(Collection<Long> requisitionListIds);

    /** Number of items per requisition for a page of requisitions (one grouped query). */
    @Query("select i.requisitionList.id as requisitionListId, count(i) as itemCount "
            + "from RequisitionListItem i where i.requisitionList.id in :ids group by i.requisitionList.id")
    List<ItemCount> countByRequisitionListIds(@Param("ids") Collection<Long> requisitionListIds);

    /** requisition id -> number of items (requisitions without items are absent). */
    default Map<Long, Long> itemCountMap(Collection<Long> requisitionListIds) {
        if (requisitionListIds == null || requisitionListIds.isEmpty()) {
            return Map.of();
        }
        return countByRequisitionListIds(requisitionListIds).stream()
                .collect(Collectors.toMap(ItemCount::getRequisitionListId, ItemCount::getItemCount));
    }

    /** Projection of {@link #countByRequisitionListIds}. */
    interface ItemCount {
        Long getRequisitionListId();

        Long getItemCount();
    }
}
