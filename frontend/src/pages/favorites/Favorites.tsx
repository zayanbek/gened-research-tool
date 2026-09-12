import "./Favorites.css";

import Header from "../../components/header/Header";
import ResultsCard from "../../components/resultsCard/ResultsCard";
import DescriptionPanel from "../../components/descriptionPanel/DescriptionPanel";
import { getFavoritedCourses } from "../../api/courses";

import type { CourseSearchResult } from "../../types/CourseSearchResult";

import { useEffect, useState } from "react";

export default function Favorites() {
  const [results, setResults] = useState<CourseSearchResult[]>([]);
  const [loading, setLoading] = useState(false);

  const [selectedCourseId, setSelectedCourseId] = useState<number | null>(null);

  async function loadResults() {
    setLoading(true);

    try {
      const stored = localStorage.getItem("favoriteCourses");

      // No favorites have been saved yet
      if (!stored) {
        setResults([]);
        return;
      }

      const ids: number[] = JSON.parse(stored);

      // No IDs in the favorites list
      if (ids.length === 0) {
        setResults([]);
        return;
      }

      const response = await getFavoritedCourses(ids);

      setResults(response);
    } catch (err) {
      console.error("Failed to load favorite courses:", err);
      setResults([]);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadResults();
  }, []);

  return (
    <div className="page">
      <Header />

      <main className="favorites-results">
        <section className="favorites-results__content">
          {loading ? (
            <p>Loading...</p>
          ) : results.length === 0 ? (
            <p>No favorited courses.</p>
          ) : (
            results.map((course) => (
              <ResultsCard
                key={course.id}
                course={course}
                onClick={() => {
                  if (selectedCourseId === course.id) {
                    setSelectedCourseId(null);
                  } else {
                    setSelectedCourseId(course.id);
                  }
                }}
              />
            ))
          )}
        </section>

        <DescriptionPanel courseId={selectedCourseId} />
      </main>
    </div>
  );
}
