export type SignLanguageCode = 'ISL' | 'ASL' | 'BSL';

export type LessonCategory =
  | 'ALPHABET'
  | 'GREETINGS'
  | 'FAMILY'
  | 'NUMBERS'
  | 'DAILY_LIFE'
  | 'EMERGENCY';

export type Locale = 'en' | 'hi';

export type ThemeMode = 'cream' | 'night' | 'high-contrast';

export type MainTab = 'home' | 'lessons' | 'practice' | 'tools' | 'settings';

export type ToolsSubTab =
  | 'compare'
  | 'dictionary'
  | 'sentence'
  | 'guides'
  | 'emergency';

export type LearningGoal = 'general' | 'family' | 'school' | 'emergency';

export interface LanguageMeta {
  code: SignLanguageCode;
  fullName: string;
  hindiName: string;
  alphabetStyle: string;
  accentHex: string;
  accentBg: string;
  shortSummary: string;
}

export interface SignItem {
  id: string;
  language: SignLanguageCode;
  word: string;
  wordHindi: string;
  category: LessonCategory;
  letter: string;
  handshape: string;
  location: string;
  movement: string;
  palmOrientation: string;
  facialExpression: string;
  difficulty: 'Beginner' | 'Intermediate' | 'Advanced';
  explanation: string;
  explanationHindi: string;
  hints: string[];
  sourceAttribution: string;
  twoHanded: boolean;
  compareKey: string;
  regionalVariation: string;
  motionSteps: string[];
}

export interface LessonModule {
  id: string;
  language: SignLanguageCode;
  category: LessonCategory;
  order: number;
  descriptionEn: string;
  descriptionHi: string;
  signIds: string[];
}

export interface LearnGuideSection {
  sectionIndex: number;
  titleEn: string;
  titleHi: string;
  summary: string;
  keyPoints: string[];
  languageDifferenceNote: string;
  matchingCategory: LessonCategory;
}

export interface EmergencyPhrase {
  id: string;
  label: string;
  phraseEn: string;
  phraseHi: string;
  signId: string;
  cue: string;
}

export interface CompareEntry {
  compareKey: string;
  titleEn: string;
  titleHi: string;
  islSign?: SignItem;
  aslSign?: SignItem;
  bslSign?: SignItem;
}

export interface ScenarioStep {
  id: string;
  speaker: string;
  promptEn: string;
  promptHi: string;
  targetWord: string;
  compareKey: string;
}

export interface RealLifeScenario {
  id: string;
  titleEn: string;
  titleHi: string;
  setting: string;
  steps: ScenarioStep[];
}

export interface BadgeItem {
  id: string;
  title: string;
  description: string;
  unlocked: boolean;
}

export interface UserProgress {
  xp: number;
  streakDays: number;
  practicedIds: string[];
  masteredIds: string[];
  emergencyPracticed: boolean;
}
