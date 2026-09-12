import type { GpaHistoryDto } from "./GpaHistoryDto";
import type { TeacherInformationDto } from "./TeacherInformationDto";

export interface CourseDescriptionSearchResult {
  subject: string;
  number: number;
  title: string;
  description: string;
  creditHours: string;
  sectionInfo: string;
  sectionTitle: string;
  sectionCreditHours: string;
  gpaHistory: GpaHistoryDto[];
  teacherInformation: TeacherInformationDto[];
}
