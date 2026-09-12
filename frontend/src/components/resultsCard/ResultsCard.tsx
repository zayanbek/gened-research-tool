import "./ResultsCard.css";

import { useState } from "react";
import { Heart } from "lucide-react";

import type { CourseSearchResult } from "../../types/CourseSearchResult";

type ResultsCardProps = {
  course: CourseSearchResult;
  onClick: () => void;
};

const FAVORITES_KEY = "favoriteCourses";

const genEdClass: Record<string, string> = {
  ACP: "tag--acp",

  HUM: "tag--hum",
  HP: "tag--hum",
  LA: "tag--hum",

  SBS: "tag--sbs",
  BSC: "tag--sbs",
  SS: "tag--sbs",

  NAT: "tag--nat",
  LS: "tag--nat",
  PS: "tag--nat",

  CS: "tag--cs",
  NW: "tag--cs",
  US: "tag--cs",
  WCC: "tag--cs",

  QR: "tag--qr",
  QR1: "tag--qr",
  QR2: "tag--qr",
};

export default function ResultsCard({ course, onClick }: ResultsCardProps) {
  const [isFavorite, setIsFavorite] = useState(() => {
    const storedFavorites = localStorage.getItem(FAVORITES_KEY);

    if (!storedFavorites) {
      return false;
    }

    const favoriteIds = new Set<number>(JSON.parse(storedFavorites));

    return favoriteIds.has(course.id);
  });

  const handleFavorite = (e: React.MouseEvent<HTMLButtonElement>) => {
    e.stopPropagation();

    const storedFavorites = localStorage.getItem(FAVORITES_KEY);

    const favoriteIds = new Set<number>(
      storedFavorites ? JSON.parse(storedFavorites) : [],
    );

    if (favoriteIds.has(course.id)) {
      favoriteIds.delete(course.id);
      setIsFavorite(false);
    } else {
      favoriteIds.add(course.id);
      setIsFavorite(true);
    }

    localStorage.setItem(FAVORITES_KEY, JSON.stringify([...favoriteIds]));
  };

  return (
    <aside className="results-card" onClick={onClick}>
      <button
        className={`results-card__favorite ${
          isFavorite ? "results-card__favorite--active" : ""
        }`}
        onClick={handleFavorite}
        aria-label={isFavorite ? "Unfavorite course" : "Favorite course"}
      >
        <Heart size={26} strokeWidth={2.5} fill={isFavorite ? "red" : "none"} />
      </button>

      <label className="results-card__subject-code">
        {course.subject} {course.number}
      </label>

      <h2 className="results-card__subject-name">{course.title}</h2>

      <div className="results-card__geneds">
        {course.genEdCodes.map((code) => (
          <span
            key={code}
            className={`results-card__tag ${genEdClass[code] ?? ""}`}
          >
            {code}
          </span>
        ))}
      </div>
    </aside>
  );
}
