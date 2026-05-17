export interface LessonSummaryDto {
  id: string
  title: string
  orderIndex: number
  durationMinutes: number
  isCompleted: boolean
}

export interface CourseDto {
  id: string
  title: string
  description: string
  isPublished: boolean
  videoUrl: string | null
  thumbnailUrl: string | null
  instructorId: string
  instructorName: string
  lessons: LessonSummaryDto[]
  totalLessons: number
  totalDurationMinutes: number
}

export interface AssignmentDto {
  id: string
  title: string
  description: string
  instructions: string | null
  starterCode: string | null
  maxAttempts: number
  timeLimitMinutes: number
  courseId: string
  courseTitle: string
  attemptsUsed: number
  lastStatus: string
}

export interface QuizDto {
  id: string
  title: string
  description: string
  timeLimitMinutes: number
  passingScore: number
  questions: QuestionDto[]
}

export interface QuestionDto {
  id: string
  text: string
  type: 'SINGLE_CHOICE' | 'MULTIPLE_CHOICE' | 'CODE_FILL'
  points: number
  options: AnswerOptionDto[]
}

export interface AnswerOptionDto {
  id: string
  text: string
}

export interface ExecutionProgress {
  type: string
  assignmentId: string
  testNumber: number
  totalTests: number
  testName: string
  passed: boolean
  output: string
  errorOutput: string
  executionTimeMs: number
  feedback: string
}
