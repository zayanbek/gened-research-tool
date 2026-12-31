import type { CourseSearchRequest } from "../types/CourseSearchRequest";
import type { RateMyProfessorDto } from "../types/RateMyProfessorDto";

export const API_URL =
  import.meta.env.VITE_API_URL ?? "http://localhost:8080";

export async function searchCourses(filters: CourseSearchRequest) {
  const params = new URLSearchParams();

  if (filters.subject) params.append("subject", filters.subject.toString());

  if (filters.number !== undefined)
    params.append("number", filters.number.toString());

  if (filters.level !== undefined)
    params.append("level", filters.level.toString());

  if (filters.minGpa !== undefined)
    params.append("minGpa", filters.minGpa.toString());

  if (filters.maxGpa !== undefined)
    params.append("maxGpa", filters.maxGpa.toString());

  if (filters.title) params.append("title", filters.title.toString());

  if (filters.offered) params.append("wasOffered", "true");

  if (filters.sortBy !== undefined)
    params.append("sortBy", filters.sortBy.toString());

  if (filters.sortDirection !== undefined)
    params.append("sortDirection", filters.sortDirection.toString());

  filters.genEdCodes?.forEach((code) => params.append("genEdCodes", code));

  const response = await fetch(`${API_URL}/courses?${params.toString()}`);

  if (!response.ok) {
    throw new Error("Search failed");
  }

  return response.json();
}

export async function getCourseDescription(id: number | null) {
  const response = await fetch(`${API_URL}/courses/${id}`);

  if (!response.ok) {
    throw new Error("Search failed");
  }

  return response.json();
}

export async function getFavoritedCourses(ids: number[]) {
  const params = new URLSearchParams();

  params.append("ids", ids.join(","));

  const response = await fetch(
    `${API_URL}/courses/lookup?${params.toString()}`,
  );

  if (!response.ok) {
    throw new Error("Failed to get favorited courses");
  }

  return response.json();
}

export async function getProfessorRating(
  name: string,
): Promise<RateMyProfessorDto> {
  const response = await fetch(
    `${API_URL}/rate-my-professor/professors/${encodeURIComponent(name)}`,
  );

  if (!response.ok) {
    throw new Error("Failed to load rating");
  }

  return response.json();
}