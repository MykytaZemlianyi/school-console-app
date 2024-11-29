package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public interface GroupDao extends JpaRepository<Group, Integer> {
    @Query(Constants.FIND_GROUPS_WITH_STUDENT_COUNT)
    List<Group> findWithStudentCount(@Param("studentCount") int studentCount);
}
