package com.opsplatform.backend.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.opsplatform.backend.entity.Action;
import com.opsplatform.backend.entity.enums.ActionStatus;
import com.opsplatform.backend.entity.enums.ActionCategory;
import com.opsplatform.backend.entity.enums.ActionPriority;


@Repository
public interface ActionRepository extends JpaRepository<Action, Long> {


    // Custom query method to find actions by their status
    //For PROPOSED Action for Approval-Workflow
    List<Action> findByStatus(ActionStatus status);

    // For Execution-Workflow: Get actions by status, ordered by priority (high to low) and proposed timestamp (oldest to newest)
    List<Action> findByStatusOrderByPriorityDescProposedAtAsc(ActionStatus status);

    // Custom query method to find actions by their category
    List<Action> findByActionCategory(ActionCategory category);

    // Find all actions triggered by a specific alert rule. Shows the connection between automatic detection and actions.
    List<Action> findByRelatedDataSourceId(Long dataSourceId);

    // Find all actions triggered by a specific alert. For Reports and analysis over action effectiveness.
    List<Action> findByTriggeredByAlertId(Long alertId);

    // Find all actions proposed within a specific time range, based on their proposed timestamp.
    // Useful for generating reports on actions taken during incidents.
    List<Action> findByProposedAtBetween(LocalDateTime start, LocalDateTime end);

    // Find all actions by their status and priority. Useful for prioritizing action execution.
    List<Action> findByStatusAndPriority(ActionStatus status, ActionPriority priority);

    // Count the number of actions by their status. Useful for dashboard statistics.
    long countByStatus(ActionStatus status);

    // Check if an action exists by its ID
    boolean existsById(Long id);



    
}
