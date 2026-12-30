package com.zayan.gened_researcher_tool.service;

import com.zayan.gened_researcher_tool.dto.*;

import com.zayan.gened_researcher_tool.entity.CourseInformation;
import com.zayan.gened_researcher_tool.entity.DistinctCourse;
import com.zayan.gened_researcher_tool.entity.CourseGenEd;

import com.zayan.gened_researcher_tool.entity.Instructor;
import com.zayan.gened_researcher_tool.exception.CourseNotFoundException;
import com.zayan.gened_researcher_tool.repository.DistinctCourseRepository;
import com.zayan.gened_researcher_tool.exception.InvalidTeacherNameException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import jakarta.persistence.criteria.Join;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;




@Service
public class CourseService {
    
    private final DistinctCourseRepository distinctCourseRepository;
    private final RateMyProfessorService rateMyProfessorService;
    private static final Logger log = LoggerFactory.getLogger(CourseService.class);

    public CourseService(DistinctCourseRepository distinctCourseRepository, RateMyProfessorService rateMyProfessorService) {
        this.distinctCourseRepository = distinctCourseRepository;
        this.rateMyProfessorService = rateMyProfessorService;
    }

    public List<CourseSearchResultDto> searchCourses(CourseSearchRequestDto request) {

        Specification<DistinctCourse> spec = buildSpecification(request);

        Sort sort = buildSort(request.getSortBy(), request.getSortDirection());

        List<DistinctCourse> courses = distinctCourseRepository.findAll(spec, sort);

        return courses.stream()
                .map(this::toCourseSearchDto)
                .toList();
    }

    public CourseDescriptionResultDto getCourse(int id) {

        if (id <= 0) {
            throw new CourseNotFoundException("Course id must be greater than zero");
        }

        DistinctCourse course = distinctCourseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course with id " + id + " not found"));

        return new CourseDescriptionResultDto(
                course,
                getSortedGpaHistory(course),
                getSortedTeacherInformation(course)
        );

    }

    public List<CourseSearchResultDto> getCourses(List<Integer> ids) {
         if (ids == null || ids.isEmpty()) return List.of();

         List<DistinctCourse> courses = distinctCourseRepository.findAllById(ids);

         Map<Integer, DistinctCourse> coursesById = courses.stream()
                 .collect(Collectors.toMap(
                         DistinctCourse::getId,
                         course -> course
                 ));

         return ids.stream()
                 .map(coursesById::get)
                 .filter(Objects::nonNull)
                 .map(this::toCourseSearchDto)
                 .toList();
    }

    private List<GpaHistoryDto> getSortedGpaHistory(DistinctCourse course) {
        return course.getStatistics()
                .stream()
                .collect(   Collectors.groupingBy(
                        stat -> stat.getYear() + "|" + stat.getTerm()
                ))
                .values()
                .stream()
                .map(group -> {
                    CourseInformation first = group.getFirst();

                    double averageGpa = group.stream()
                            .mapToDouble(CourseInformation::getGpa)
                            .average()
                            .orElse(0.0);

                    return new GpaHistoryDto(
                            first.getYear(),
                            first.getTerm(),
                            averageGpa
                    );
                })
                .sorted(
                        Comparator
                                .comparing(GpaHistoryDto::getYear)
                                .thenComparing(dto -> switch (dto.getTerm()) {
                                    case "Spring" -> 0;
                                    case "Summer" -> 1;
                                    case "Fall" -> 2;
                                    default -> 3;
                                })
                )
                .toList();
    }

    private List<TeacherInformationDto> getSortedTeacherInformation(DistinctCourse course) {
        return course.getStatistics().stream()
                .map(CourseInformation::getInstructor)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        Instructor::getId,
                        i -> new TeacherInformationDto(
                                i.getName(),
                                i.getTimesExcellent(),
                                i.getTimesOutstanding(),
                                getRatingOrEmpty(i.getName())
                        ),
                        (a, b) -> a
                ))
                .values()
                .stream()
                .sorted(
                        Comparator.comparingInt(
                                        (TeacherInformationDto t) -> t.getExcellent() + t.getOutstanding()
                                )
                                .reversed()
                                .thenComparing(TeacherInformationDto::getName)
                )
                .toList();
    }

    private CourseSearchResultDto toCourseSearchDto(DistinctCourse course) {

        List<String> genEdCodes = course.getGenEds()
                .stream()
                .map(g -> g.getCategory().getCode())
                .toList();

        return new CourseSearchResultDto(
                course.getId(),
                course.getSubject(),
                course.getNumber(),
                course.getCourseTitle(),
                course.getAverageGpa(),
                genEdCodes,
                course.isWasOffered()
        );
    }

    private Specification<DistinctCourse> buildSpecification(CourseSearchRequestDto request) {

        Specification<DistinctCourse> spec = Specification.unrestricted();

        if (request.getSubject() != null && !request.getSubject().isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(
                            cb.lower(root.get("subject")),
                            request.getSubject().toLowerCase()
                    ));
        }

        if (request.getNumber() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(
                            root.get("number"),
                            request.getNumber()
                    ));
        }

        if (request.getLevel() != null) {
            int min = request.getLevel();
            int max = request.getLevel() + 99;

            spec = spec.and((root, query, cb) ->
                    cb.between(
                            root.get("number"),
                            min,
                            max
                    ));
        }

        if (request.getMinGpa() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(
                            root.get("averageGpa"),
                            request.getMinGpa()
                    ));
        }

        if (request.getMaxGpa() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(
                            root.get("averageGpa"),
                            request.getMaxGpa()
                    ));
        }

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(
                            cb.lower(root.get("courseTitle")),
                            "%" + request.getTitle().toLowerCase() + "%"
                    ));
        }

        if (request.getGenEdCodes() != null && !request.getGenEdCodes().isEmpty()) {

            spec = spec.and((root, query, cb) -> {

                Join<DistinctCourse, CourseGenEd> genEd =
                        root.join("genEds");

                query.distinct(true);

                return genEd.get("category")
                        .get("code")
                        .in(request.getGenEdCodes());
            });
        }

        if (request.getWasOffered() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(
                            root.get("wasOffered"),
                            request.getWasOffered()
                    ));
        }

        return spec;
    }

    private Sort buildSort(String sortBy, String sortDirection) {

        String field = switch (sortBy == null ? "" : sortBy.toLowerCase()) {
            case "subject" -> "subject";
            case "number" -> "number";
            case "title" -> "courseTitle";
            case "gpa" -> "averageGpa";
            case "offered" -> "wasOffered";
//          case "level" -> "level";

            default -> "number";
        };

        Sort.Direction direction =
                "desc".equalsIgnoreCase(sortDirection)
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        return Sort.by(direction, field);
    }

    private RateMyProfessorDto getRatingOrEmpty(String instructorName) {
        try {
            return rateMyProfessorService.getProfessor(instructorName);
        } catch (RestClientException | InvalidTeacherNameException e) {
            log.warn("Could not load rating for {}: {}", instructorName, e.getMessage());
            return RateMyProfessorDto.empty(instructorName);
        }
    }



}
