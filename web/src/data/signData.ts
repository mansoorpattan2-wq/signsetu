import type {
  BadgeItem,
  CompareEntry,
  EmergencyPhrase,
  LanguageMeta,
  LearnGuideSection,
  LearningGoal,
  LessonCategory,
  LessonModule,
  RealLifeScenario,
  SignItem,
  SignLanguageCode,
} from '../types';

export const LANGUAGES: Record<SignLanguageCode, LanguageMeta> = {
  ISL: {
    code: 'ISL',
    fullName: 'Indian Sign Language',
    hindiName: 'भारतीय सांकेतिक भाषा',
    alphabetStyle: 'Mostly two-handed alphabet',
    accentHex: '#FF8F1F',
    accentBg: 'var(--saffron-soft)',
    shortSummary:
      'Standardized across India (ISLRTC); uses two-handed fingerspelling and distinct grammar.',
  },
  ASL: {
    code: 'ASL',
    fullName: 'American Sign Language',
    hindiName: 'अमेरिकी सांकेतिक भाषा',
    alphabetStyle: 'One-handed alphabet',
    accentHex: '#3B3FA0',
    accentBg: 'var(--indigo-soft)',
    shortSummary:
      'Widely used in North America; uses one-handed fingerspelling and topic-comment structure.',
  },
  BSL: {
    code: 'BSL',
    fullName: 'British Sign Language',
    hindiName: 'ब्रिटिश सांकेतिक भाषा',
    alphabetStyle: 'Two-handed alphabet',
    accentHex: '#14B8A6',
    accentBg: 'var(--teal-soft)',
    shortSummary:
      'Official sign language of the UK; uses two-handed fingerspelling and distinct regional signs.',
  },
};

export const CATEGORY_LABELS: Record<
  LessonCategory,
  { en: string; hi: string }
> = {
  ALPHABET: { en: 'Alphabet', hi: 'वर्णमाला' },
  GREETINGS: { en: 'Greetings', hi: 'अभिवादन' },
  FAMILY: { en: 'Family', hi: 'परिवार' },
  NUMBERS: { en: 'Numbers', hi: 'संख्याएँ' },
  DAILY_LIFE: { en: 'Daily Life', hi: 'दैनिक जीवन' },
  EMERGENCY: { en: 'Emergency', hi: 'आपातकाल' },
};

const ISL_SRC =
  'ISLRTC Indian Sign Language Dictionary (Public Educational Reference)';
const ASL_SRC =
  'ASL Public Educational Reference (One-Handed Fingerspelling & Core Lexicon)';
const BSL_SRC =
  'BSL Public Educational Reference (UK Two-Handed Fingerspelling & Core Lexicon)';

export const ALL_SIGNS: SignItem[] = [
  // ======================== ISL ========================
  {
    id: 'isl_a',
    language: 'ISL',
    word: 'Letter A',
    wordHindi: 'अक्षर A',
    category: 'ALPHABET',
    letter: 'A',
    handshape:
      'Two-handed: non-dominant hand open palm; dominant index finger touches non-dominant thumb tip',
    location: 'Neutral chest-level signing space',
    movement: 'Static hold with gentle tap on the thumb tip',
    palmOrientation: 'Non-dominant palm facing upward/inward; dominant finger pointing in',
    facialExpression: 'Neutral, attentive eye contact',
    difficulty: 'Beginner',
    explanation:
      "In ISL two-handed fingerspelling, vowels sit on the fingertips of the non-dominant hand starting at the thumb for 'A'.",
    explanationHindi:
      "ISL के दो-हाथ वाले अक्षर रूप में बाएँ हाथ के अंगूठे के सिरे को दाएँ हाथ की तर्जनी से स्पर्श कर 'A' बनता है।",
    hints: [
      'Keep both hands clearly inside the camera frame.',
      'Show the thumb tip clearly so it is not hidden behind fingers.',
    ],
    sourceAttribution: ISL_SRC,
    twoHanded: true,
    compareKey: 'letter_a',
    regionalVariation:
      'ISLRTC standard two-handed vowel position across India; minor hand-angle habits vary locally.',
    motionSteps: [
      'Open non-dominant hand comfortably',
      'Point dominant index finger',
      'Touch thumb tip lightly',
    ],
  },
  {
    id: 'isl_b',
    language: 'ISL',
    word: 'Letter B',
    wordHindi: 'अक्षर B',
    category: 'ALPHABET',
    letter: 'B',
    handshape:
      'Two-handed: thumb and index of both hands form two loops pressed together',
    location: 'Center chest space',
    movement: "Bring both 'O' loops side by side like spectacles",
    palmOrientation: 'Palms facing inward/forward so the double loop is visible',
    facialExpression: 'Neutral',
    difficulty: 'Beginner',
    explanation:
      'Both hands form small thumb-index circles and touch side by side to trace the two bowls of the letter B.',
    explanationHindi:
      'दोनों हाथों की अंगूठे और तर्जनी से गोल आकार बनाकर पास लाएँ—यह अक्षर B दर्शाता है।',
    hints: ['Avoid overlapping fingers; leave clear space inside each loop.'],
    sourceAttribution: ISL_SRC,
    twoHanded: true,
    compareKey: 'letter_b',
    regionalVariation:
      "ISLRTC standardized two-handed 'B'; older regional schools occasionally keep fingers slightly rounded.",
    motionSteps: [
      'Form thumb-index circle on left hand',
      'Form matching circle on right hand',
      'Touch knuckles together',
    ],
  },
  {
    id: 'isl_c',
    language: 'ISL',
    word: 'Letter C',
    wordHindi: 'अक्षर C',
    category: 'ALPHABET',
    letter: 'C',
    handshape: 'Dominant thumb and index finger curved into an open C arc',
    location: 'Mid-chest height',
    movement: 'Steady hold facing forward/side',
    palmOrientation: 'Sideways so the C curve is clearly readable',
    facialExpression: 'Neutral',
    difficulty: 'Beginner',
    explanation:
      "Curl the index finger and thumb into a crisp half-moon 'C' shape.",
    explanationHindi: "तर्जनी और अंगूठे को मोड़कर स्पष्ट 'C' आकार बनाएँ।",
    hints: ['Keep the remaining fingers curled away so the C outline stands out.'],
    sourceAttribution: ISL_SRC,
    twoHanded: false,
    compareKey: 'letter_c',
    regionalVariation: 'Consistent across Indian metro & state Deaf schools under ISLRTC.',
    motionSteps: [
      'Curve thumb and index into arc',
      'Tuck other fingers gently',
      'Hold steady for 1 second',
    ],
  },
  {
    id: 'isl_namaste',
    language: 'ISL',
    word: 'Namaste / Hello',
    wordHindi: 'नमस्ते',
    category: 'GREETINGS',
    letter: 'N',
    handshape: 'Flat open palms pressed together in Anjali mudra',
    location: 'Center of chest',
    movement: 'Bring palms together gently with a slight respectful nod',
    palmOrientation: 'Palms facing each other',
    facialExpression: 'Warm smile with friendly eye contact',
    difficulty: 'Beginner',
    explanation:
      'Press both flat palms together at chest height while offering a welcoming smile.',
    explanationHindi:
      'दोनों खुली हथेलियों को छाती के सामने जोड़ें और मुस्कान के साथ हल्का सिर झुकाएँ।',
    hints: [
      'Keep shoulders relaxed and elbows natural.',
      'Smile — facial expression carries warmth in ISL.',
    ],
    sourceAttribution: ISL_SRC,
    twoHanded: true,
    compareKey: 'hello',
    regionalVariation:
      'Formal greeting nationwide; friends in metro Deaf clubs also use a relaxed open-palm wave.',
    motionSteps: [
      'Raise both flat palms',
      'Meet gently at chest center',
      'Add a warm nod',
    ],
  },
  {
    id: 'isl_thank_you',
    language: 'ISL',
    word: 'Thank You',
    wordHindi: 'धन्यवाद',
    category: 'GREETINGS',
    letter: 'T',
    handshape: 'Flat dominant hand with fingers together',
    location: 'Starts near chin/mouth and moves outward',
    movement: 'Smooth arc forward and slightly downward toward the listener',
    palmOrientation: 'Palm facing inward near chin, turning upward as it extends',
    facialExpression: 'Sincere smile and gentle head nod',
    difficulty: 'Beginner',
    explanation:
      'Touch fingertips lightly near the chin/lips and extend the open hand forward in appreciation.',
    explanationHindi:
      'उंगलियों को ठोड़ी के पास लाकर आगे की ओर आभार भाव से बढ़ाएँ।',
    hints: ['Do not touch the nose; begin at the chin/lower lip level.'],
    sourceAttribution: ISL_SRC,
    twoHanded: false,
    compareKey: 'thank_you',
    regionalVariation:
      'ISLRTC chin-to-forward sign; older regional variants touch the forehead or press palms lightly.',
    motionSteps: [
      'Bring flat fingertips near chin',
      'Arc smoothly forward',
      'End with relaxed open palm',
    ],
  },
  {
    id: 'isl_please',
    language: 'ISL',
    word: 'Please',
    wordHindi: 'कृपया',
    category: 'GREETINGS',
    letter: 'P',
    handshape:
      'Open flat palms together or dominant hand circling gently over chest',
    location: 'Chest center',
    movement: 'Gentle forward request motion or calm circular rub on chest',
    palmOrientation: 'Inward',
    facialExpression: 'Polite, questioning/soft eyebrows',
    difficulty: 'Beginner',
    explanation:
      'Show polite request with a calm open hand over the heart/chest paired with polite facial expression.',
    explanationHindi:
      'सीने के बीच खुली हथेली से विनम्र भाव के साथ अनुरोध संकेत करें।',
    hints: ['Keep movement slow and gentle.'],
    sourceAttribution: ISL_SRC,
    twoHanded: false,
    compareKey: 'please',
    regionalVariation:
      'Chest-circle and pressed-palm request variants are both understood across North and South India.',
    motionSteps: [
      'Place open palm lightly at chest',
      'Move in a smooth small circle',
      'Maintain polite expression',
    ],
  },
  {
    id: 'isl_mother',
    language: 'ISL',
    word: 'Mother',
    wordHindi: 'माँ',
    category: 'FAMILY',
    letter: 'M',
    handshape:
      'Dominant thumb and index pinch/touch nose side (traditional female marker) + flat palm',
    location: 'Side of nose then open chest level',
    movement: 'Light touch near nose wing followed by gentle forward open hand',
    palmOrientation: 'Inward then downward',
    facialExpression: 'Warm, affectionate expression',
    difficulty: 'Intermediate',
    explanation:
      'In ISL, female family signs begin with the feminine nose-stud marker before showing the parent sign.',
    explanationHindi:
      'ISL में स्त्री संबंधी परिवार संकेतों की शुरुआत नाक के पास हल्के स्पर्श चिह्न से होती है।',
    hints: ['Use a light, clear touch rather than covering your face.'],
    sourceAttribution: ISL_SRC,
    twoHanded: false,
    compareKey: 'mother',
    regionalVariation:
      'Traditional nose-marker + flat palm; younger urban signers sometimes drop the prefix in casual speech.',
    motionSteps: [
      'Touch side of nose lightly',
      'Bring flat hand forward',
      'Keep face clearly visible',
    ],
  },
  {
    id: 'isl_father',
    language: 'ISL',
    word: 'Father',
    wordHindi: 'पिता',
    category: 'FAMILY',
    letter: 'F',
    handshape:
      'Index finger traces mustache/upper lip line (masculine marker) + flat hand',
    location: 'Above upper lip moving outward',
    movement: 'Short horizontal brush at upper lip then open palm forward',
    palmOrientation: 'Inward',
    facialExpression: 'Respectful, calm',
    difficulty: 'Intermediate',
    explanation:
      'Masculine family signs in ISL begin with a brief mustache marker above the upper lip.',
    explanationHindi:
      'ISL में पुरुष संबंधी परिवार संकेत ऊपरी होंठ के पास मूँछ चिह्न से प्रारंभ होते हैं।',
    hints: ['Keep the hand below the nose so mouth visibility remains clear.'],
    sourceAttribution: ISL_SRC,
    twoHanded: false,
    compareKey: 'father',
    regionalVariation:
      'Upper-lip mustache marker + open palm is widely recognized; some Southern dialects vary ending palm height.',
    motionSteps: [
      'Brush index gently above upper lip',
      'Extend flat palm outward',
      'Hold briefly',
    ],
  },
  {
    id: 'isl_one',
    language: 'ISL',
    word: 'Number 1',
    wordHindi: 'संख्या 1',
    category: 'NUMBERS',
    letter: '1',
    handshape:
      'Index finger extended straight upward; thumb and remaining fingers closed',
    location: 'Shoulder/chest level',
    movement: 'Static hold',
    palmOrientation: 'Palm facing outward toward listener',
    facialExpression: 'Neutral',
    difficulty: 'Beginner',
    explanation:
      'Raise one index finger clearly at chest-shoulder height with palm facing forward.',
    explanationHindi:
      'कंधे के स्तर पर हथेली सामने रखकर तर्जनी उंगली सीधी ऊपर करें।',
    hints: ['Face palm forward so all fingers are unambiguous.'],
    sourceAttribution: ISL_SRC,
    twoHanded: false,
    compareKey: 'number_1',
    regionalVariation:
      'ISLRTC teaches palm outward; informal counting in some regions turns palm slightly sideways.',
    motionSteps: [
      'Close thumb over curled fingers',
      'Extend index straight up',
      'Hold steady',
    ],
  },
  {
    id: 'isl_five',
    language: 'ISL',
    word: 'Number 5',
    wordHindi: 'संख्या 5',
    category: 'NUMBERS',
    letter: '5',
    handshape: 'All five fingers spread openly',
    location: 'Shoulder height',
    movement: 'Static hold',
    palmOrientation: 'Palm facing forward',
    facialExpression: 'Neutral',
    difficulty: 'Beginner',
    explanation: 'Spread all four fingers and thumb cleanly with palm outward.',
    explanationHindi:
      'पाँचों उंगलियाँ खोलकर हथेली सामने की ओर दिखाएँ।',
    hints: ['Separate fingers slightly so camera frames count all five.'],
    sourceAttribution: ISL_SRC,
    twoHanded: false,
    compareKey: 'number_5',
    regionalVariation:
      'Consistent across Indian regions; rapid counting may angle fingers slightly diagonally.',
    motionSteps: [
      'Open palm cleanly',
      'Spread five digits',
      'Hold facing camera',
    ],
  },
  {
    id: 'isl_water',
    language: 'ISL',
    word: 'Water',
    wordHindi: 'पानी',
    category: 'DAILY_LIFE',
    letter: 'W',
    handshape: 'Cupped hand / curved fingers',
    location: 'Near mouth',
    movement: 'Tilt hand gently as if sipping from a glass',
    palmOrientation: 'Inward toward mouth',
    facialExpression: 'Natural neutral expression',
    difficulty: 'Intermediate',
    explanation:
      'Mime tipping a small cup toward your lips cleanly without blocking your face.',
    explanationHindi:
      'मुँह के पास मुड़ी हथेली से पानी पीने की सहज क्रिया दिखाएँ।',
    hints: [
      'Stop just in front of the chin so the camera still sees your face.',
    ],
    sourceAttribution: ISL_SRC,
    twoHanded: false,
    compareKey: 'water',
    regionalVariation:
      'Glass-sipping mime is standard; localized variants in parts of South India tap mouth with thumb/finger.',
    motionSteps: [
      'Curve fingers in C-cup shape',
      'Raise near lower lip',
      'Tilt lightly twice',
    ],
  },
  {
    id: 'isl_food',
    language: 'ISL',
    word: 'Food / Eat',
    wordHindi: 'भोजन / खाना',
    category: 'DAILY_LIFE',
    letter: 'E',
    handshape: 'All five fingertips gathered together in a pinch (flattened O)',
    location: 'Moving toward mouth',
    movement: 'Tap gathered fingertips gently toward lips twice',
    palmOrientation: 'Inward',
    facialExpression: 'Neutral',
    difficulty: 'Intermediate',
    explanation:
      'Gather all fingertips together and bring toward the mouth twice to sign Food / Eat.',
    explanationHindi:
      'पाँचों उंगलियों के सिरे मिलाकर मुँह की ओर दो बार लाएँ।',
    hints: ['Use two clean taps rather than fast flapping.'],
    sourceAttribution: ISL_SRC,
    twoHanded: false,
    compareKey: 'food',
    regionalVariation:
      'Gathered fingertips to lips is standard; regional habits vary between one or two taps.',
    motionSteps: [
      'Gather fingertips together',
      'Bring toward mouth',
      'Repeat gently once',
    ],
  },
  {
    id: 'isl_help',
    language: 'ISL',
    word: 'Help',
    wordHindi: 'मदद',
    category: 'EMERGENCY',
    letter: 'H',
    handshape:
      'Closed fist (thumbs-up) resting on flat open non-dominant palm',
    location: 'Center chest',
    movement: 'Lift both hands upward together firmly',
    palmOrientation: 'Base palm up; fist sideways',
    facialExpression: 'Urgent, focused eyebrows when asking for help',
    difficulty: 'Advanced',
    explanation:
      'Place a closed fist on your open support palm and lift both upward to signal Help.',
    explanationHindi:
      'खुली हथेली पर मुट्ठी रखकर दोनों हाथों को ऊपर की ओर उठाएँ।',
    hints: ['Show urgency on your face when requesting real help.'],
    sourceAttribution: ISL_SRC,
    twoHanded: true,
    compareKey: 'help',
    regionalVariation:
      'Standard across India; direction of lift adapts to show who is helping whom.',
    motionSteps: [
      'Open support palm upward',
      'Place closed fist on palm',
      'Lift both hands together',
    ],
  },
  {
    id: 'isl_doctor',
    language: 'ISL',
    word: 'Doctor',
    wordHindi: 'डॉक्टर',
    category: 'EMERGENCY',
    letter: 'D',
    handshape:
      'Dominant fingers tap inside wrist pulse point of non-dominant hand',
    location: 'In front of chest',
    movement: 'Two gentle pulse taps on the wrist',
    palmOrientation:
      'Non-dominant wrist facing up; dominant fingertips pointing down',
    facialExpression: 'Focused/concerned if urgent',
    difficulty: 'Advanced',
    explanation:
      'Tap two fingers gently onto the opposite inner wrist pulse point.',
    explanationHindi:
      'दूसरे हाथ की कलाई के अंदरूनी हिस्से (नाड़ी स्थान) पर दो उंगलियों से हल्का स्पर्श करें।',
    hints: [
      'Keep wrist turned slightly toward camera so the tap is visible.',
    ],
    sourceAttribution: ISL_SRC,
    twoHanded: true,
    compareKey: 'doctor',
    regionalVariation:
      'Pulse-tap on wrist is standard ISLRTC; some states add a stethoscope-around-neck cue.',
    motionSteps: [
      'Hold non-dominant wrist upturned',
      'Tap pulse spot with two fingers',
      'Repeat cleanly',
    ],
  },
  {
    id: 'isl_hospital',
    language: 'ISL',
    word: 'Hospital',
    wordHindi: 'अस्पताल',
    category: 'EMERGENCY',
    letter: 'H',
    handshape: "Two extended fingers (or index) tracing a medical '+' cross",
    location: 'Upper arm / chest front',
    movement: "Draw vertical line then horizontal line of a plus '+'",
    palmOrientation: 'Inward',
    facialExpression: 'Serious / urgent',
    difficulty: 'Advanced',
    explanation:
      "Trace a clear '+' cross on the upper sleeve or chest space to indicate Hospital.",
    explanationHindi: "बाँह या छाती के सामने '+' का चिह्न बनाएँ।",
    hints: ['Make two crisp perpendicular strokes.'],
    sourceAttribution: ISL_SRC,
    twoHanded: false,
    compareKey: 'hospital',
    regionalVariation:
      "Medical '+' cross is universal; signed either on upper sleeve or chest depending on shirt sleeve.",
    motionSteps: [
      'Trace vertical stroke down',
      'Trace horizontal stroke across',
      'Keep strokes crisp',
    ],
  },
  {
    id: 'isl_police',
    language: 'ISL',
    word: 'Police',
    wordHindi: 'पुलिस',
    category: 'EMERGENCY',
    letter: 'P',
    handshape: 'Flat hand/cupped fingers touching shoulder strap / badge area',
    location: 'Shoulder / upper chest',
    movement: 'Tap shoulder epaulette or badge twice',
    palmOrientation: 'Downward/inward',
    facialExpression: 'Alert',
    difficulty: 'Advanced',
    explanation: 'Tap the shoulder rank/badge area to sign Police in ISL.',
    explanationHindi:
      'कंधे के बैज/रैंक वाले हिस्से पर हल्का स्पर्श कर पुलिस संकेत करें।',
    hints: ['Keep elbow out slightly so camera sees the shoulder tap.'],
    sourceAttribution: ISL_SRC,
    twoHanded: false,
    compareKey: 'police',
    regionalVariation:
      'Shoulder badge tap (ISLRTC); older/regional variants also use crossed-wrist handcuffs or cap-salute.',
    motionSteps: [
      'Raise hand to shoulder',
      'Tap badge spot twice',
      'Hold alert gaze',
    ],
  },

  // ======================== ASL ========================
  {
    id: 'asl_a',
    language: 'ASL',
    word: 'Letter A',
    wordHindi: 'अक्षर A',
    category: 'ALPHABET',
    letter: 'A',
    handshape:
      'One-handed: fingers closed gently into palm; thumb rests upright alongside index knuckle',
    location: 'Shoulder/chest dominant side',
    movement: 'Static hold',
    palmOrientation: 'Palm facing forward',
    facialExpression: 'Neutral',
    difficulty: 'Beginner',
    explanation:
      "ASL uses a single dominant hand for the alphabet. For 'A', close four fingers down and rest the thumb vertically along the side.",
    explanationHindi:
      "ASL वर्णमाला एक हाथ से बनती है। 'A' के लिए चारों उंगलियाँ मोड़कर अंगूठा बगल में सीधा रखें।",
    hints: ["Do not tuck thumb across the front (that makes 'S')."],
    sourceAttribution: ASL_SRC,
    twoHanded: false,
    compareKey: 'letter_a',
    regionalVariation:
      'Standardized across US & Canada; rapid fingerspelling slightly relaxes finger curl.',
    motionSteps: [
      'Curl four fingers into palm',
      'Rest thumb upright on side',
      'Face palm forward',
    ],
  },
  {
    id: 'asl_b',
    language: 'ASL',
    word: 'Letter B',
    wordHindi: 'अक्षर B',
    category: 'ALPHABET',
    letter: 'B',
    handshape:
      'One-handed: four fingers straight together upward; thumb folded across palm',
    location: 'Shoulder height',
    movement: 'Static hold',
    palmOrientation: 'Palm facing forward',
    facialExpression: 'Neutral',
    difficulty: 'Beginner',
    explanation:
      'Hold four fingers straight and together while folding the thumb cleanly across the center of the palm.',
    explanationHindi:
      'चारों उंगलियाँ सीधी मिलाकर ऊपर रखें और अंगूठे को हथेली के सामने मोड़ें।',
    hints: ['Keep fingers joined together rather than spread like 4.'],
    sourceAttribution: ASL_SRC,
    twoHanded: false,
    compareKey: 'letter_b',
    regionalVariation: 'Standardized across North America.',
    motionSteps: [
      'Extend four fingers together',
      'Fold thumb across palm',
      'Hold facing camera',
    ],
  },
  {
    id: 'asl_c',
    language: 'ASL',
    word: 'Letter C',
    wordHindi: 'अक्षर C',
    category: 'ALPHABET',
    letter: 'C',
    handshape:
      'All fingers curved together opposite curved thumb forming a C cup',
    location: 'Shoulder height',
    movement: 'Static hold angled slightly so C shape is visible',
    palmOrientation: 'Angled inward/sideways',
    facialExpression: 'Neutral',
    difficulty: 'Beginner',
    explanation:
      "Curve all four fingers together opposite the thumb to form a crisp one-handed 'C'.",
    explanationHindi:
      "चारों उंगलियों और अंगूठे को घुमाकर स्पष्ट 'C' आकार बनाएँ।",
    hints: ['Angle slightly sideways so camera sees the open gap.'],
    sourceAttribution: ASL_SRC,
    twoHanded: false,
    compareKey: 'letter_c',
    regionalVariation: 'Uniform across ASL regions.',
    motionSteps: [
      'Curve fingers & thumb into C',
      'Angle slightly to side',
      'Hold steady',
    ],
  },
  {
    id: 'asl_hello',
    language: 'ASL',
    word: 'Hello',
    wordHindi: 'नमस्ते / हेलो',
    category: 'GREETINGS',
    letter: 'H',
    handshape: 'Flat open B-hand with thumb tucked or relaxed',
    location: 'Starts near dominant temple / forehead corner',
    movement: 'Crisp outward salute arc away from forehead',
    palmOrientation: 'Forward/downward',
    facialExpression: 'Warm smile',
    difficulty: 'Beginner',
    explanation:
      'Touch side of forehead with flat fingertips and sweep outward in a friendly salute.',
    explanationHindi:
      'माथे के किनारे खुली हथेली रखकर बाहर की ओर सलाम जैसा संकेत करें।',
    hints: ['Keep movement smooth and cheerful.'],
    sourceAttribution: ASL_SRC,
    twoHanded: false,
    compareKey: 'hello',
    regionalVariation:
      'Temple salute is standard; casual greetings also use a relaxed open-hand wave.',
    motionSteps: [
      'Place open hand near temple',
      'Sweep outward smoothly',
      'Smile warmly',
    ],
  },
  {
    id: 'asl_thank_you',
    language: 'ASL',
    word: 'Thank You',
    wordHindi: 'धन्यवाद',
    category: 'GREETINGS',
    letter: 'T',
    handshape: 'Flat open hand',
    location: 'Chin',
    movement: 'Starts at chin and drops forward cleanly',
    palmOrientation: 'Inward',
    facialExpression: 'Sincere smile',
    difficulty: 'Beginner',
    explanation:
      'Touch chin with fingertips of a flat hand and move outward toward the person you are thanking.',
    explanationHindi: 'ठोड़ी से खुली हथेली सामने की ओर बढ़ाकर धन्यवाद दें।',
    hints: ['Do not touch under the chin; start on the front of the chin.'],
    sourceAttribution: ASL_SRC,
    twoHanded: false,
    compareKey: 'thank_you',
    regionalVariation:
      'One-handed chin-forward is standard; two-handed symmetrical form conveys deep gratitude.',
    motionSteps: ['Touch chin gently', 'Move open palm forward', 'Smile'],
  },
  {
    id: 'asl_mother',
    language: 'ASL',
    word: 'Mother',
    wordHindi: 'माँ',
    category: 'FAMILY',
    letter: 'M',
    handshape: 'Open 5-hand',
    location: 'Thumb tip taps chin twice',
    movement: 'Two light taps on chin',
    palmOrientation: 'Sideways',
    facialExpression: 'Warm',
    difficulty: 'Intermediate',
    explanation:
      'In ASL, female family signs sit on the lower face/chin; tap an open 5-hand thumb on the chin.',
    explanationHindi:
      'ASL में खुली पाँच उंगलियों के साथ अंगूठे से ठोड़ी पर दो बार हल्का स्पर्श करें।',
    hints: ['Keep fingers open and visible.'],
    sourceAttribution: ASL_SRC,
    twoHanded: false,
    compareKey: 'mother',
    regionalVariation:
      'Standard 5-hand tap on chin; fast casual signing may wiggle fingers or tap once.',
    motionSteps: [
      'Open 5-hand',
      'Tap thumb on chin twice',
      'Keep face unobstructed',
    ],
  },
  {
    id: 'asl_father',
    language: 'ASL',
    word: 'Father',
    wordHindi: 'पिता',
    category: 'FAMILY',
    letter: 'F',
    handshape: 'Open 5-hand',
    location: 'Thumb tip taps forehead twice',
    movement: 'Two light taps on forehead',
    palmOrientation: 'Sideways',
    facialExpression: 'Warm',
    difficulty: 'Intermediate',
    explanation:
      'In ASL, male family signs sit on the upper face/forehead; tap an open 5-hand thumb on the forehead.',
    explanationHindi:
      'ASL में खुली पाँच उंगलियों के साथ अंगूठे से माथे पर दो बार हल्का स्पर्श करें।',
    hints: ['Male signs = forehead, female signs = chin in ASL.'],
    sourceAttribution: ASL_SRC,
    twoHanded: false,
    compareKey: 'father',
    regionalVariation:
      'Standard 5-hand tap on forehead; Black ASL and Southern dialects retain high forehead placement.',
    motionSteps: [
      'Open 5-hand',
      'Tap thumb on forehead twice',
      'Hold clearly',
    ],
  },
  {
    id: 'asl_one',
    language: 'ASL',
    word: 'Number 1',
    wordHindi: 'संख्या 1',
    category: 'NUMBERS',
    letter: '1',
    handshape: 'Index finger up; other fingers closed',
    location: 'Chest/shoulder height',
    movement: 'Static hold',
    palmOrientation: 'Inward toward signer for ASL 1–5',
    facialExpression: 'Neutral',
    difficulty: 'Beginner',
    explanation:
      'In ASL, numbers 1 through 5 are typically signed with the palm facing inward toward the signer.',
    explanationHindi:
      'ASL में 1 से 5 तक की संख्याओं में हथेली स्वयं की ओर रहती है।',
    hints: ['Notice the ASL palm-inward convention for 1–5!'],
    sourceAttribution: ASL_SRC,
    twoHanded: false,
    compareKey: 'number_1',
    regionalVariation:
      'Cardinal 1–5 faces palm inward; ordinal/counting contexts (scores, time, age) can turn palm outward.',
    motionSteps: ['Raise index finger', 'Turn palm inward', 'Hold steady'],
  },
  {
    id: 'asl_water',
    language: 'ASL',
    word: 'Water',
    wordHindi: 'पानी',
    category: 'DAILY_LIFE',
    letter: 'W',
    handshape:
      'W-handshape (three middle fingers up, thumb & pinky touching)',
    location: 'Chin',
    movement: 'Index finger taps chin twice',
    palmOrientation: 'Inward/sideways',
    facialExpression: 'Neutral',
    difficulty: 'Intermediate',
    explanation:
      "Form the ASL letter 'W' with three fingers up and tap the index side against your chin twice.",
    explanationHindi:
      "तीन उंगलियों से 'W' बनाकर ठोड़ी पर दो बार हल्का स्पर्श करें।",
    hints: ["Very different from ISL's cup-sipping sign!"],
    sourceAttribution: ASL_SRC,
    twoHanded: false,
    compareKey: 'water',
    regionalVariation:
      'W-hand on chin is widely standard across US & Canada; casual signing taps near lower-lip corner.',
    motionSteps: [
      'Form W handshape',
      'Tap index edge on chin',
      'Repeat once',
    ],
  },
  {
    id: 'asl_help',
    language: 'ASL',
    word: 'Help',
    wordHindi: 'मदद',
    category: 'EMERGENCY',
    letter: 'H',
    handshape: 'Thumbs-up A-fist resting on flat open non-dominant palm',
    location: 'Center chest',
    movement: 'Lift both hands upward',
    palmOrientation: 'Support palm upward',
    facialExpression: 'Urgent when needed',
    difficulty: 'Advanced',
    explanation:
      'Rest a thumbs-up fist on your open support palm and lift both upward cleanly.',
    explanationHindi:
      'खुली हथेली पर अंगूठा-ऊपर मुट्ठी रखकर दोनों को ऊपर उठाएँ।',
    hints: ['Keep both hands centered in frame.'],
    sourceAttribution: ASL_SRC,
    twoHanded: true,
    compareKey: 'help',
    regionalVariation:
      'Standard base-palm lift across North America; directional path shows who receives help.',
    motionSteps: [
      'Open support palm',
      'Place A-fist on palm',
      'Lift upward together',
    ],
  },
  {
    id: 'asl_doctor',
    language: 'ASL',
    word: 'Doctor',
    wordHindi: 'डॉक्टर',
    category: 'EMERGENCY',
    letter: 'D',
    handshape: "Curved 'D' or 'M' hand tapping inner wrist",
    location: 'Inner wrist of non-dominant arm',
    movement: 'Two pulse taps on wrist',
    palmOrientation: 'Wrist upward',
    facialExpression: 'Focused',
    difficulty: 'Advanced',
    explanation:
      'Tap the inner wrist pulse point cleanly twice using a curved D/M handshape.',
    explanationHindi:
      'कलाई के अंदरूनी हिस्से पर दो बार स्पर्श कर डॉक्टर संकेत करें।',
    hints: ['Keep inner wrist tilted toward camera.'],
    sourceAttribution: ASL_SRC,
    twoHanded: true,
    compareKey: 'doctor',
    regionalVariation:
      "Both 'D'-hand and 'M'-hand ('medic') wrist-tap variants are widely accepted across US regions.",
    motionSteps: ['Turn wrist upward', 'Tap pulse twice', 'Keep face visible'],
  },
  {
    id: 'asl_hospital',
    language: 'ASL',
    word: 'Hospital',
    wordHindi: 'अस्पताल',
    category: 'EMERGENCY',
    letter: 'H',
    handshape: 'H-handshape (index + middle extended together)',
    location: 'Non-dominant upper arm',
    movement: "Draw '+' cross on upper arm",
    palmOrientation: 'Inward',
    facialExpression: 'Serious / urgent',
    difficulty: 'Advanced',
    explanation:
      "Use the ASL 'H' handshape to draw a medical cross on your opposite upper arm.",
    explanationHindi:
      "दो उंगलियों (H) से विपरीत बाँह पर '+' का चिह्न बनाएँ।",
    hints: ['Keep upper arm inside the camera frame.'],
    sourceAttribution: ASL_SRC,
    twoHanded: false,
    compareKey: 'hospital',
    regionalVariation:
      "H-hand '+' on upper arm is standard; older regional variants occasionally fingerspell H-O-S-P.",
    motionSteps: [
      'Form H handshape',
      'Stroke down on upper arm',
      "Stroke across to form '+'",
    ],
  },
  {
    id: 'asl_police',
    language: 'ASL',
    word: 'Police',
    wordHindi: 'पुलिस',
    category: 'EMERGENCY',
    letter: 'P',
    handshape: 'C-handshape / curved badge hand',
    location: 'Left upper chest (badge position)',
    movement: 'Tap badge position twice',
    palmOrientation: 'Inward',
    facialExpression: 'Alert',
    difficulty: 'Advanced',
    explanation:
      'Place a curved C-hand over the upper chest badge spot and tap twice.',
    explanationHindi:
      'सीने के बाएँ बैज स्थान पर घुमावदार हाथ से दो बार स्पर्श करें।',
    hints: ['Keep hand below collarbone.'],
    sourceAttribution: ASL_SRC,
    twoHanded: false,
    compareKey: 'police',
    regionalVariation:
      "C-hand badge tap on upper chest is standard; some regions use 'P'-hand at shoulder/badge.",
    motionSteps: [
      'Form C-shape',
      'Tap upper chest badge area',
      'Repeat once',
    ],
  },

  // ======================== BSL ========================
  {
    id: 'bsl_a',
    language: 'BSL',
    word: 'Letter A',
    wordHindi: 'अक्षर A',
    category: 'ALPHABET',
    letter: 'A',
    handshape:
      'Two-handed: dominant index points cleanly to tip of non-dominant thumb',
    location: 'Center chest',
    movement: 'Light tap on thumb tip',
    palmOrientation: 'Non-dominant palm facing signer/up',
    facialExpression: 'Neutral',
    difficulty: 'Beginner',
    explanation:
      'BSL uses a two-handed alphabet; vowels A, E, I, O, U sit on the fingertips from thumb to pinky.',
    explanationHindi:
      "BSL दो-हाथ वर्णमाला में बाएँ अंगूठे के सिरे को छूकर 'A' बनता है।",
    hints: ['Keep both hands clearly centered inside frame.'],
    sourceAttribution: BSL_SRC,
    twoHanded: true,
    compareKey: 'letter_a',
    regionalVariation:
      'Uniform two-handed vowel position across England, Scotland, Wales, and Northern Ireland.',
    motionSteps: [
      'Open non-dominant hand',
      'Point dominant index',
      'Touch thumb tip',
    ],
  },
  {
    id: 'bsl_b',
    language: 'BSL',
    word: 'Letter B',
    wordHindi: 'अक्षर B',
    category: 'ALPHABET',
    letter: 'B',
    handshape: 'Two-handed: both hands form thumb-index loops pressed together',
    location: 'Center chest',
    movement: 'Steady double-loop hold',
    palmOrientation: 'Facing camera',
    facialExpression: 'Neutral',
    difficulty: 'Beginner',
    explanation:
      "Form two thumb-and-index circles and touch them side by side for BSL 'B'.",
    explanationHindi: 'दोनों हाथों से दो छोटे गोल आकार बनाकर पास लाएँ।',
    hints: [
      'Notice BSL and ISL share historical two-handed fingerspelling roots.',
    ],
    sourceAttribution: BSL_SRC,
    twoHanded: true,
    compareKey: 'letter_b',
    regionalVariation:
      'Uniform UK two-handed fingerspelling (left/right dominance mirrors naturally).',
    motionSteps: [
      'Make loop on left hand',
      'Make loop on right hand',
      'Touch knuckles together',
    ],
  },
  {
    id: 'bsl_c',
    language: 'BSL',
    word: 'Letter C',
    wordHindi: 'अक्षर C',
    category: 'ALPHABET',
    letter: 'C',
    handshape: 'Dominant thumb and index finger curved into an open C',
    location: 'Chest height',
    movement: 'Static hold',
    palmOrientation: 'Sideways',
    facialExpression: 'Neutral',
    difficulty: 'Beginner',
    explanation:
      'Curve thumb and index finger into a clean C arc while keeping other fingers relaxed.',
    explanationHindi: "अंगूठे और तर्जनी से स्पष्ट 'C' आकार बनाएँ।",
    hints: ['Keep remaining fingers tucked.'],
    sourceAttribution: BSL_SRC,
    twoHanded: false,
    compareKey: 'letter_c',
    regionalVariation: 'Standard UK C shape across all BSL regions.',
    motionSteps: [
      'Curve thumb and index',
      'Tuck other fingers',
      'Hold steady',
    ],
  },
  {
    id: 'bsl_hello',
    language: 'BSL',
    word: 'Hello',
    wordHindi: 'नमस्ते / हेलो',
    category: 'GREETINGS',
    letter: 'H',
    handshape: 'Open flat hand',
    location: 'Side of head / shoulder',
    movement: 'Gentle side-to-side wave',
    palmOrientation: 'Forward',
    facialExpression: 'Friendly smile',
    difficulty: 'Beginner',
    explanation:
      'A relaxed open-palm wave near shoulder/head height accompanied by a warm smile.',
    explanationHindi:
      'कंधे के पास खुली हथेली हल्के से हिलाकर मुस्कान के साथ अभिवादन करें।',
    hints: ['Keep wave natural and unhurried.'],
    sourceAttribution: BSL_SRC,
    twoHanded: false,
    compareKey: 'hello',
    regionalVariation:
      'Open wave is understood nationwide; some UK regions pair with slight head nod & lip pattern.',
    motionSteps: [
      'Raise open hand',
      'Wave gently side-to-side',
      'Smile warmly',
    ],
  },
  {
    id: 'bsl_thank_you',
    language: 'BSL',
    word: 'Thank You',
    wordHindi: 'धन्यवाद',
    category: 'GREETINGS',
    letter: 'T',
    handshape: 'Flat hand',
    location: 'Chin',
    movement: 'Starts at chin and extends smoothly outward/down',
    palmOrientation: 'Inward',
    facialExpression: 'Warm nod',
    difficulty: 'Beginner',
    explanation:
      'Touch the chin with flat fingertips and move forward gently to express thanks.',
    explanationHindi: 'ठोड़ी से खुली हथेली आगे बढ़ाकर धन्यवाद कहें।',
    hints: ['Pair with a polite nod.'],
    sourceAttribution: BSL_SRC,
    twoHanded: false,
    compareKey: 'thank_you',
    regionalVariation:
      'Chin-outward flat hand is widespread; Northern dialects sometimes shorten the forward sweep.',
    motionSteps: ['Fingertips near chin', 'Extend forward', 'Gentle nod'],
  },
  {
    id: 'bsl_mother',
    language: 'BSL',
    word: 'Mother',
    wordHindi: 'माँ',
    category: 'FAMILY',
    letter: 'M',
    handshape:
      'Two-handed: fingerspell M-M (three dominant fingers tap non-dominant open palm twice)',
    location: 'Center chest',
    movement: 'Two crisp taps of three fingers on open palm',
    palmOrientation: 'Base palm up',
    facialExpression: 'Warm',
    difficulty: 'Intermediate',
    explanation:
      "BSL commonly signs Mother by tapping the two-handed 'M' twice on the non-dominant palm.",
    explanationHindi:
      "BSL में दाएँ हाथ की तीन उंगलियों से बाईं हथेली पर दो बार स्पर्श कर 'Mother' संकेत बनता है।",
    hints: ['Keep three fingers together clearly.'],
    sourceAttribution: BSL_SRC,
    twoHanded: true,
    compareKey: 'mother',
    regionalVariation:
      'Two-handed M-M is standard across most of Great Britain; older/Northern Ireland lexical variants exist.',
    motionSteps: [
      'Open support palm',
      'Place 3 dominant fingers on palm',
      'Tap twice',
    ],
  },
  {
    id: 'bsl_father',
    language: 'BSL',
    word: 'Father',
    wordHindi: 'पिता',
    category: 'FAMILY',
    letter: 'F',
    handshape:
      'Two-handed: index and middle of both hands cross/tap twice (F-F)',
    location: 'Center chest',
    movement: 'Tap crossed two-finger shapes twice',
    palmOrientation: 'Inward',
    facialExpression: 'Warm',
    difficulty: 'Intermediate',
    explanation:
      "BSL signs Father with two crisp taps of the two-handed BSL 'F' fingerspelling.",
    explanationHindi:
      'BSL में दोनों हाथों की दो उंगलियों को क्रॉस कर दो बार स्पर्श करें।',
    hints: ['Keep both hands centered.'],
    sourceAttribution: BSL_SRC,
    twoHanded: true,
    compareKey: 'father',
    regionalVariation:
      'Two-handed F-F is standard across England, Scotland, and Wales; local lexical variants exist in NI.',
    motionSteps: [
      'Form two-finger F cross',
      'Tap twice cleanly',
      'Keep face visible',
    ],
  },
  {
    id: 'bsl_one',
    language: 'BSL',
    word: 'Number 1',
    wordHindi: 'संख्या 1',
    category: 'NUMBERS',
    letter: '1',
    handshape: 'Index finger up',
    location: 'Shoulder level',
    movement: 'Static hold',
    palmOrientation: 'Palm forward (varies regionally in UK)',
    facialExpression: 'Neutral',
    difficulty: 'Beginner',
    explanation: 'Extend index finger upright cleanly at shoulder height.',
    explanationHindi: 'तर्जनी उंगली सीधी ऊपर कर संख्या 1 दिखाएँ।',
    hints: ['Note BSL has rich regional variations across the UK.'],
    sourceAttribution: BSL_SRC,
    twoHanded: false,
    compareKey: 'number_1',
    regionalVariation:
      'BSL number dialects vary strongly across London, Manchester, Birmingham, Glasgow, and Bristol (palm inward vs outward).',
    motionSteps: [
      'Raise index finger',
      'Keep other fingers closed',
      'Hold steady',
    ],
  },
  {
    id: 'bsl_water',
    language: 'BSL',
    word: 'Water',
    wordHindi: 'पानी',
    category: 'DAILY_LIFE',
    letter: 'W',
    handshape: 'Cupped hand / relaxed fist',
    location: 'Near mouth/chin',
    movement: 'Gentle tilt as if drinking from cup',
    palmOrientation: 'Inward',
    facialExpression: 'Neutral',
    difficulty: 'Intermediate',
    explanation:
      'Tilt a cupped hand lightly toward your mouth twice (regional variants also exist in BSL).',
    explanationHindi:
      'मुँह के पास कप आकार के हाथ को हल्का झुकाकर पानी का संकेत करें।',
    hints: ["Don't block your face completely."],
    sourceAttribution: BSL_SRC,
    twoHanded: false,
    compareKey: 'water',
    regionalVariation:
      "Cupped drink mime is understood widely; Southern vs Northern UK dialects also use 'W' or chin-brush variants.",
    motionSteps: ['Cup hand lightly', 'Bring near chin', 'Tilt gently twice'],
  },
  {
    id: 'bsl_help',
    language: 'BSL',
    word: 'Help',
    wordHindi: 'मदद',
    category: 'EMERGENCY',
    letter: 'H',
    handshape: 'Thumbs-up fist supported on flat open palm',
    location: 'Chest level',
    movement: 'Raise both hands upward firmly',
    palmOrientation: 'Support palm upward',
    facialExpression: 'Urgent',
    difficulty: 'Advanced',
    explanation:
      'Support closed fist on open palm and lift together to request help.',
    explanationHindi: 'खुली हथेली पर मुट्ठी रखकर ऊपर उठाएँ।',
    hints: ['Keep movement clear and urgent.'],
    sourceAttribution: BSL_SRC,
    twoHanded: true,
    compareKey: 'help',
    regionalVariation:
      'Support-palm lift is used across UK regions; movement direction indicates helper -> recipient.',
    motionSteps: [
      'Open support palm',
      'Place closed fist on palm',
      'Lift upward',
    ],
  },
  {
    id: 'bsl_doctor',
    language: 'BSL',
    word: 'Doctor',
    wordHindi: 'डॉक्टर',
    category: 'EMERGENCY',
    letter: 'D',
    handshape: 'Two fingers tapping inner wrist pulse',
    location: 'Inner wrist',
    movement: 'Tap pulse twice',
    palmOrientation: 'Wrist upward',
    facialExpression: 'Focused',
    difficulty: 'Advanced',
    explanation: 'Tap two fingers gently onto the inner wrist pulse point.',
    explanationHindi:
      'कलाई की नाड़ी पर दो उंगलियों से दो बार स्पर्श करें।',
    hints: ['Angle wrist toward camera.'],
    sourceAttribution: BSL_SRC,
    twoHanded: true,
    compareKey: 'doctor',
    regionalVariation:
      "Inner-wrist pulse tap is standard; some Scottish/Northern regions combine with 'D' initialization.",
    motionSteps: ['Hold wrist up', 'Tap pulse twice', 'Keep steady'],
  },
  {
    id: 'bsl_hospital',
    language: 'BSL',
    word: 'Hospital',
    wordHindi: 'अस्पताल',
    category: 'EMERGENCY',
    letter: 'H',
    handshape: "Index/two fingers drawing '+' cross",
    location: 'Upper arm / chest',
    movement: 'Vertical then horizontal stroke',
    palmOrientation: 'Inward',
    facialExpression: 'Serious',
    difficulty: 'Advanced',
    explanation: "Draw a clear '+' cross on the upper arm or chest space.",
    explanationHindi: "बाँह या छाती पर '+' का चिह्न बनाएँ।",
    hints: ['Two crisp strokes.'],
    sourceAttribution: BSL_SRC,
    twoHanded: false,
    compareKey: 'hospital',
    regionalVariation:
      "Upper-arm '+' cross is standard across the UK; chest cross or 'H' variant also occurs regionally.",
    motionSteps: ['Stroke down', 'Stroke across', 'Pause cleanly'],
  },
  {
    id: 'bsl_police',
    language: 'BSL',
    word: 'Police',
    wordHindi: 'पुलिस',
    category: 'EMERGENCY',
    letter: 'P',
    handshape:
      'Flat hand/index tapping opposite wrist (handcuffs) or shoulder badge',
    location: 'Wrist / upper arm',
    movement: 'Crisp tap twice',
    palmOrientation: 'Downward',
    facialExpression: 'Alert',
    difficulty: 'Advanced',
    explanation:
      'Tap wrist/cuff position cleanly twice to indicate Police in BSL.',
    explanationHindi: 'कलाई पर दो बार स्पष्ट स्पर्श कर पुलिस संकेत करें।',
    hints: ['Regional BSL signs vary across London, Scotland & Wales.'],
    sourceAttribution: BSL_SRC,
    twoHanded: true,
    compareKey: 'police',
    regionalVariation:
      'Opposite-wrist handcuff tap is common in London/South; shoulder-badge or helmet cue occurs in Scotland/North.',
    motionSteps: [
      'Hold non-dominant wrist',
      'Tap upper wrist twice',
      'Maintain alert gaze',
    ],
  },
];

export const LESSON_MODULES: LessonModule[] = [
  // ISL
  {
    id: 'isl_lesson_alphabet',
    language: 'ISL',
    category: 'ALPHABET',
    order: 1,
    descriptionEn: 'Two-handed ISL fingerspelling basics (A–C)',
    descriptionHi: 'दो-हाथ ISL वर्णमाला की शुरुआत',
    signIds: ['isl_a', 'isl_b', 'isl_c'],
  },
  {
    id: 'isl_lesson_greetings',
    language: 'ISL',
    category: 'GREETINGS',
    order: 2,
    descriptionEn: 'Warm everyday Indian greetings & politeness',
    descriptionHi: 'दैनिक अभिवादन और विनम्रता',
    signIds: ['isl_namaste', 'isl_thank_you', 'isl_please'],
  },
  {
    id: 'isl_lesson_family',
    language: 'ISL',
    category: 'FAMILY',
    order: 3,
    descriptionEn: 'Essential family members with gender markers',
    descriptionHi: 'परिवार के प्रमुख सदस्य',
    signIds: ['isl_mother', 'isl_father'],
  },
  {
    id: 'isl_lesson_numbers',
    language: 'ISL',
    category: 'NUMBERS',
    order: 4,
    descriptionEn: 'Clear counting foundations',
    descriptionHi: 'स्पष्ट गिनती के संकेत',
    signIds: ['isl_one', 'isl_five'],
  },
  {
    id: 'isl_lesson_daily',
    language: 'ISL',
    category: 'DAILY_LIFE',
    order: 5,
    descriptionEn: 'Everyday needs like water and meals',
    descriptionHi: 'पानी, भोजन और दैनिक आवश्यकताएँ',
    signIds: ['isl_water', 'isl_food'],
  },
  {
    id: 'isl_lesson_emergency',
    language: 'ISL',
    category: 'EMERGENCY',
    order: 6,
    descriptionEn: 'Critical help, doctor, hospital and police signs',
    descriptionHi: 'आपातकालीन सहायता, डॉक्टर, अस्पताल और पुलिस',
    signIds: ['isl_help', 'isl_doctor', 'isl_hospital', 'isl_police'],
  },

  // ASL
  {
    id: 'asl_lesson_alphabet',
    language: 'ASL',
    category: 'ALPHABET',
    order: 1,
    descriptionEn: 'One-handed ASL fingerspelling (A–C)',
    descriptionHi: 'एक-हाथ ASL वर्णमाला',
    signIds: ['asl_a', 'asl_b', 'asl_c'],
  },
  {
    id: 'asl_lesson_greetings',
    language: 'ASL',
    category: 'GREETINGS',
    order: 2,
    descriptionEn: 'Friendly ASL greetings',
    descriptionHi: 'ASL अभिवादन',
    signIds: ['asl_hello', 'asl_thank_you'],
  },
  {
    id: 'asl_lesson_family',
    language: 'ASL',
    category: 'FAMILY',
    order: 3,
    descriptionEn: 'Forehead vs chin ASL family signs',
    descriptionHi: 'ASL परिवार संकेत',
    signIds: ['asl_mother', 'asl_father'],
  },
  {
    id: 'asl_lesson_numbers',
    language: 'ASL',
    category: 'NUMBERS',
    order: 4,
    descriptionEn: 'Palm-inward ASL numbers',
    descriptionHi: 'ASL संख्या नियम',
    signIds: ['asl_one'],
  },
  {
    id: 'asl_lesson_daily',
    language: 'ASL',
    category: 'DAILY_LIFE',
    order: 5,
    descriptionEn: 'Everyday ASL vocabulary',
    descriptionHi: 'दैनिक ASL शब्द',
    signIds: ['asl_water'],
  },
  {
    id: 'asl_lesson_emergency',
    language: 'ASL',
    category: 'EMERGENCY',
    order: 6,
    descriptionEn: 'ASL emergency & medical signs',
    descriptionHi: 'आपातकालीन ASL संकेत',
    signIds: ['asl_help', 'asl_doctor', 'asl_hospital', 'asl_police'],
  },

  // BSL
  {
    id: 'bsl_lesson_alphabet',
    language: 'BSL',
    category: 'ALPHABET',
    order: 1,
    descriptionEn: 'Two-handed BSL fingerspelling (A–C)',
    descriptionHi: 'दो-हाथ BSL वर्णमाला',
    signIds: ['bsl_a', 'bsl_b', 'bsl_c'],
  },
  {
    id: 'bsl_lesson_greetings',
    language: 'BSL',
    category: 'GREETINGS',
    order: 2,
    descriptionEn: 'Polite BSL greetings',
    descriptionHi: 'BSL अभिवादन',
    signIds: ['bsl_hello', 'bsl_thank_you'],
  },
  {
    id: 'bsl_lesson_family',
    language: 'BSL',
    category: 'FAMILY',
    order: 3,
    descriptionEn: 'Two-handed BSL family signs',
    descriptionHi: 'BSL परिवार संकेत',
    signIds: ['bsl_mother', 'bsl_father'],
  },
  {
    id: 'bsl_lesson_numbers',
    language: 'BSL',
    category: 'NUMBERS',
    order: 4,
    descriptionEn: 'BSL counting foundations',
    descriptionHi: 'BSL संख्याएँ',
    signIds: ['bsl_one'],
  },
  {
    id: 'bsl_lesson_daily',
    language: 'BSL',
    category: 'DAILY_LIFE',
    order: 5,
    descriptionEn: 'Everyday BSL needs',
    descriptionHi: 'दैनिक BSL शब्द',
    signIds: ['bsl_water'],
  },
  {
    id: 'bsl_lesson_emergency',
    language: 'BSL',
    category: 'EMERGENCY',
    order: 6,
    descriptionEn: 'BSL emergency phrases',
    descriptionHi: 'आपातकालीन BSL संकेत',
    signIds: ['bsl_help', 'bsl_doctor', 'bsl_hospital', 'bsl_police'],
  },
];

export const LEARN_GUIDES: Record<SignLanguageCode, LearnGuideSection[]> = {
  ISL: [
    {
      sectionIndex: 1,
      titleEn: 'About Indian Sign Language',
      titleHi: 'ISL का परिचय',
      summary:
        'ISL is a natural, visual-spatial language used across India with standardized vocabulary published by ISLRTC.',
      keyPoints: [
        'Used by millions of Deaf Indians across states',
        'Has its own grammar distinct from Hindi and English',
        'Standardized dictionaries maintained by ISLRTC',
      ],
      languageDifferenceNote:
        'Unlike ASL, ISL primarily uses two hands for fingerspelling and incorporates Indian cultural markers such as Namaste and nose/mustache markers for family.',
      matchingCategory: 'GREETINGS',
    },
    {
      sectionIndex: 2,
      titleEn: 'Five Parts of a Sign',
      titleHi: 'संकेत के पाँच अंग',
      summary:
        'Every ISL sign combines Handshape, Location, Movement, Palm Orientation, and Non-Manual Markers (Facial Expression).',
      keyPoints: [
        'Handshape: exact finger configuration',
        'Location: chest, chin, nose, or neutral space',
        'Movement: path, speed, and repetition',
        'Palm Orientation: inward, outward, up, down',
        'Facial Expression: eyebrows, nod, mouthing',
      ],
      languageDifferenceNote:
        "Changing even one parameter (e.g. palm direction) can change a sign's meaning.",
      matchingCategory: 'GREETINGS',
    },
    {
      sectionIndex: 3,
      titleEn: 'ISL Alphabet',
      titleHi: 'ISL वर्णमाला',
      summary:
        'ISL fingerspelling predominantly uses both hands—vowels touch fingertips of the non-dominant hand.',
      keyPoints: [
        'Vowels A-E-I-O-U map to thumb-to-pinky tips',
        'Keep both hands visible inside the camera frame',
        'Use smooth transitions between spelled letters',
      ],
      languageDifferenceNote:
        'ASL uses a single hand for A–Z; ISL and BSL share a two-handed lineage but have distinct letter shapes.',
      matchingCategory: 'ALPHABET',
    },
    {
      sectionIndex: 4,
      titleEn: 'Numbers in ISL',
      titleHi: 'ISL में संख्याएँ',
      summary:
        'Numbers 1–5 are signed cleanly with palm facing outward at shoulder-chest level.',
      keyPoints: [
        "Spread digits cleanly so fingers don't merge",
        'Face palm outward toward the viewer',
        'Hold steady for 1 second',
      ],
      languageDifferenceNote:
        'BSL and ASL differ on how 3, 6–9, and 10 are formed; always verify language pack before signing.',
      matchingCategory: 'NUMBERS',
    },
    {
      sectionIndex: 5,
      titleEn: 'Core Signs by Theme',
      titleHi: 'विषयवार मुख्य संकेत',
      summary:
        'Start with high-frequency themes: Greetings, Family, Daily Life, and Emergency.',
      keyPoints: [
        'Greetings establish rapport and Deaf-first warmth',
        'Daily needs help families at home',
        'Emergency signs stay ready anytime',
      ],
      languageDifferenceNote:
        'ISL family signs carry explicit feminine/masculine markers before the base sign.',
      matchingCategory: 'DAILY_LIFE',
    },
    {
      sectionIndex: 6,
      titleEn: 'Grammar & Facial Expressions',
      titleHi: 'व्याकरण और चेहरे के भाव',
      summary:
        'ISL commonly follows Subject–Object–Verb / Topic–Comment order and uses eyebrow raises for questions.',
      keyPoints: [
        'Yes/No questions: raised eyebrows + slight forward lean',
        'WH-questions (Who/What/Where): furrowed brows at end of sentence',
        'Never sign with a frozen expression',
      ],
      languageDifferenceNote:
        'Sentence Builder respects sign-order concepts rather than word-for-word English/Hindi mapping.',
      matchingCategory: 'GREETINGS',
    },
    {
      sectionIndex: 7,
      titleEn: 'Common Mistakes to Avoid',
      titleHi: 'सामान्य गलतियाँ',
      summary:
        'Avoid hiding your face behind your hands, cutting off your non-dominant hand, or signing too fast.',
      keyPoints: [
        'Stand 1–2m back from the camera',
        'Avoid backlighting from windows',
        'Keep hands between waist and forehead',
      ],
      languageDifferenceNote:
        'Two-handed ISL signs require both hands clearly inside the camera mirror frame.',
      matchingCategory: 'EMERGENCY',
    },
    {
      sectionIndex: 8,
      titleEn: 'ISL Learning Roadmap',
      titleHi: 'ISL सीखने की रूपरेखा',
      summary:
        'Follow a steady progression from Alphabet & Greetings -> Family & Numbers -> Daily Life & Emergency.',
      keyPoints: [
        'Stage 1: Camera framing + 5-part awareness',
        'Stage 2: Greetings & Family',
        'Stage 3: Numbers & Daily Life',
        'Stage 4: Emergency Pack & Sentence Builder',
      ],
      languageDifferenceNote: 'Progress in ISL is tracked alongside ASL and BSL.',
      matchingCategory: 'ALPHABET',
    },
  ],
  ASL: [
    {
      sectionIndex: 1,
      titleEn: 'About American Sign Language',
      titleHi: 'ASL का परिचय',
      summary:
        'ASL is a complete visual language with its own syntax, one-handed alphabet, and rich facial grammar.',
      keyPoints: [
        'Historically linked to French Sign Language (LSF)',
        'Uses one-handed A–Z fingerspelling',
        'Distinct from English word order',
      ],
      languageDifferenceNote:
        'ASL is completely unrelated to BSL despite both countries speaking English.',
      matchingCategory: 'GREETINGS',
    },
    {
      sectionIndex: 2,
      titleEn: 'Five Parameters of ASL',
      titleHi: 'संकेत के पाँच अंग',
      summary:
        'Handshape, Location, Movement, Palm Orientation, and Non-Manual Signals (NMS).',
      keyPoints: [
        'Upper face = male family; lower face = female family',
        'Eyebrows signal Yes/No vs WH-questions',
      ],
      languageDifferenceNote:
        'Mouthing English words is not required; ASL NMS carries grammar.',
      matchingCategory: 'FAMILY',
    },
    {
      sectionIndex: 3,
      titleEn: 'ASL One-Handed Alphabet',
      titleHi: 'ASL वर्णमाला',
      summary:
        'Sign all 26 letters with one clear dominant hand at shoulder level.',
      keyPoints: [
        'Keep elbow steady — avoid bouncing',
        'Angle C/O slightly so opening stays clear',
      ],
      languageDifferenceNote:
        'Major contrast with ISL & BSL two-handed fingerspelling.',
      matchingCategory: 'ALPHABET',
    },
    {
      sectionIndex: 4,
      titleEn: 'ASL Numbers',
      titleHi: 'ASL संख्याएँ',
      summary:
        'Numbers 1–5 face inward; 6–9 touch thumb to fingers facing outward.',
      keyPoints: ['1–5 palm inward', '6–9 palm outward'],
      languageDifferenceNote: 'Orientation matters in ASL numbers.',
      matchingCategory: 'NUMBERS',
    },
    {
      sectionIndex: 5,
      titleEn: 'Core Signs by Theme',
      titleHi: 'विषयवार मुख्य संकेत',
      summary: 'Greetings, Family, Numbers, Daily Life, Emergency.',
      keyPoints: ['W-tap on chin for Water', 'Salute for Hello'],
      languageDifferenceNote:
        "Compare 'Water' in ISL vs ASL to see how independent they are.",
      matchingCategory: 'DAILY_LIFE',
    },
    {
      sectionIndex: 6,
      titleEn: 'Grammar & Facial Expressions',
      titleHi: 'व्याकरण और भाव',
      summary: 'ASL uses Topic–Comment structure and spatial referencing.',
      keyPoints: [
        'Establish time & topic first',
        'Raise eyebrows for yes/no questions',
      ],
      languageDifferenceNote: 'Direct English glossing causes confusion.',
      matchingCategory: 'GREETINGS',
    },
    {
      sectionIndex: 7,
      titleEn: 'Common Mistakes',
      titleHi: 'सामान्य गलतियाँ',
      summary:
        'Bouncing the hand while fingerspelling or flipping palm orientation on 1–5.',
      keyPoints: [
        'Keep fingerspelling crisp & still',
        'Keep chin & forehead clear',
      ],
      languageDifferenceNote:
        'Good lighting prevents finger-count confusion.',
      matchingCategory: 'EMERGENCY',
    },
    {
      sectionIndex: 8,
      titleEn: 'ASL Learning Roadmap',
      titleHi: 'ASL सीखने की रूपरेखा',
      summary:
        'Master one-handed A–Z -> Greetings & Family -> Daily Life & Emergency.',
      keyPoints: ['Practice 5 signs/day', 'Use side-by-side Compare'],
      languageDifferenceNote: 'Tracked alongside ISL and BSL.',
      matchingCategory: 'ALPHABET',
    },
  ],
  BSL: [
    {
      sectionIndex: 1,
      titleEn: 'About British Sign Language',
      titleHi: 'BSL का परिचय',
      summary:
        'BSL is the official sign language of the UK (BSL Act 2022) with rich regional dialects and two-handed fingerspelling.',
      keyPoints: [
        'Part of the BANZSL family (with Auslan & NZSL)',
        'Distinct from ASL',
        'Uses two hands for A–Z',
      ],
      languageDifferenceNote:
        'BSL fingerspelling uses two hands like ISL, while family signs like Mother/Father use fingerspelled M-M and F-F.',
      matchingCategory: 'GREETINGS',
    },
    {
      sectionIndex: 2,
      titleEn: 'Five Parts of a BSL Sign',
      titleHi: 'संकेत के पाँच अंग',
      summary:
        'Handshape, Location, Movement, Palm Orientation, and Non-Manual Features.',
      keyPoints: [
        'Lip patterns and brow movements clarify meaning',
        'Both hands stay active in two-handed signs',
      ],
      languageDifferenceNote:
        'Facial grammar distinguishes questions and statements.',
      matchingCategory: 'FAMILY',
    },
    {
      sectionIndex: 3,
      titleEn: 'BSL Alphabet',
      titleHi: 'BSL वर्णमाला',
      summary:
        'Two-handed system with vowels at the five fingertips of the passive hand.',
      keyPoints: [
        'Thumb = A, Index = E, Middle = I, Ring = O, Pinky = U',
        'Keep both hands inside frame',
      ],
      languageDifferenceNote:
        'Completely different from ASL one-handed alphabet.',
      matchingCategory: 'ALPHABET',
    },
    {
      sectionIndex: 4,
      titleEn: 'BSL Numbers',
      titleHi: 'BSL संख्याएँ',
      summary:
        'Numbers 1–5 are clean single-hand signs; regional variants exist across UK regions.',
      keyPoints: [
        'Check regional preference when conversing',
        'Keep palm clearly visible',
      ],
      languageDifferenceNote: 'Compare BSL vs ASL palm direction on 1–5.',
      matchingCategory: 'NUMBERS',
    },
    {
      sectionIndex: 5,
      titleEn: 'Core Signs by Theme',
      titleHi: 'विषयवार मुख्य संकेत',
      summary: 'Greetings, Family, Daily Life, and Emergency packs.',
      keyPoints: [
        'Hello wave',
        'M-M / F-F family signs',
        'Emergency pack access',
      ],
      languageDifferenceNote: 'Independent language pack architecture.',
      matchingCategory: 'DAILY_LIFE',
    },
    {
      sectionIndex: 6,
      titleEn: 'Grammar & Facial Expressions',
      titleHi: 'व्याकरण और भाव',
      summary: 'Topic-first ordering with expressive brow/head movements.',
      keyPoints: [
        'Raised brows for yes/no questions',
        'Head shake for negation',
      ],
      languageDifferenceNote: 'Never rely on English word order.',
      matchingCategory: 'GREETINGS',
    },
    {
      sectionIndex: 7,
      titleEn: 'Common Mistakes',
      titleHi: 'सामान्य गलतियाँ',
      summary: 'Hiding the passive hand or confusing BSL with ASL signs.',
      keyPoints: ['Keep both hands visible', 'Respect regional dialect notes'],
      languageDifferenceNote:
        'Always check which pack is active in the top bar.',
      matchingCategory: 'EMERGENCY',
    },
    {
      sectionIndex: 8,
      titleEn: 'BSL Learning Roadmap',
      titleHi: 'BSL सीखने की रूपरेखा',
      summary:
        'Two-handed vowels -> Greetings & Family -> Daily Life & Emergency.',
      keyPoints: [
        'Complete 6 themed lessons',
        'Compare ISL · ASL · BSL side by side',
      ],
      languageDifferenceNote: 'BSL progress works alongside ISL and ASL.',
      matchingCategory: 'ALPHABET',
    },
  ],
};

export const EMERGENCY_PHRASES: Record<SignLanguageCode, EmergencyPhrase[]> = {
  ISL: [
    {
      id: 'isl_em_1',
      label: 'Help',
      phraseEn: 'I need help immediately!',
      phraseHi: 'मुझे तुरंत मदद चाहिए!',
      signId: 'isl_help',
      cue: 'Fist on open palm lifted upward + urgent eyebrows',
    },
    {
      id: 'isl_em_2',
      label: 'Hospital',
      phraseEn: 'Please take me to the hospital.',
      phraseHi: 'कृपया मुझे अस्पताल ले चलें।',
      signId: 'isl_hospital',
      cue: "Trace '+' cross on upper arm / chest",
    },
    {
      id: 'isl_em_3',
      label: 'Doctor',
      phraseEn: 'Call a doctor right now.',
      phraseHi: 'अभी डॉक्टर को बुलाइए।',
      signId: 'isl_doctor',
      cue: 'Tap two fingers twice on inner wrist pulse',
    },
    {
      id: 'isl_em_4',
      label: 'Police',
      phraseEn: 'Please call the police.',
      phraseHi: 'कृपया पुलिस को बुलाइए।',
      signId: 'isl_police',
      cue: 'Tap shoulder badge twice with alert expression',
    },
  ],
  ASL: [
    {
      id: 'asl_em_1',
      label: 'Help',
      phraseEn: 'I need help!',
      phraseHi: 'मुझे मदद चाहिए!',
      signId: 'asl_help',
      cue: 'Thumbs-up fist lifted on open palm',
    },
    {
      id: 'asl_em_2',
      label: 'Hospital',
      phraseEn: 'Take me to the hospital.',
      phraseHi: 'अस्पताल ले चलें।',
      signId: 'asl_hospital',
      cue: "H-hand '+' cross on upper arm",
    },
    {
      id: 'asl_em_3',
      label: 'Doctor',
      phraseEn: 'I need a doctor.',
      phraseHi: 'मुझे डॉक्टर चाहिए।',
      signId: 'asl_doctor',
      cue: 'Tap pulse wrist twice',
    },
    {
      id: 'asl_em_4',
      label: 'Police',
      phraseEn: 'Call the police.',
      phraseHi: 'पुलिस को बुलाइए।',
      signId: 'asl_police',
      cue: 'Tap C-hand badge on upper chest',
    },
  ],
  BSL: [
    {
      id: 'bsl_em_1',
      label: 'Help',
      phraseEn: 'I need help!',
      phraseHi: 'मुझे मदद चाहिए!',
      signId: 'bsl_help',
      cue: 'Thumbs-up fist lifted on open palm',
    },
    {
      id: 'bsl_em_2',
      label: 'Hospital',
      phraseEn: 'Take me to hospital.',
      phraseHi: 'अस्पताल ले चलें।',
      signId: 'bsl_hospital',
      cue: "Trace '+' cross on upper arm",
    },
    {
      id: 'bsl_em_3',
      label: 'Doctor',
      phraseEn: 'Please call a doctor.',
      phraseHi: 'कृपया डॉक्टर बुलाएँ।',
      signId: 'bsl_doctor',
      cue: 'Tap pulse wrist twice',
    },
    {
      id: 'bsl_em_4',
      label: 'Police',
      phraseEn: 'Call the police.',
      phraseHi: 'पुलिस को बुलाइए।',
      signId: 'bsl_police',
      cue: 'Tap opposite wrist twice',
    },
  ],
};

export const COMPARE_KEYS: Array<{
  key: string;
  titleEn: string;
  titleHi: string;
}> = [
  { key: 'hello', titleEn: 'Hello / Namaste', titleHi: 'नमस्ते / हेलो' },
  { key: 'thank_you', titleEn: 'Thank You', titleHi: 'धन्यवाद' },
  { key: 'water', titleEn: 'Water', titleHi: 'पानी' },
  { key: 'mother', titleEn: 'Mother', titleHi: 'माँ' },
  { key: 'father', titleEn: 'Father', titleHi: 'पिता' },
  { key: 'help', titleEn: 'Help', titleHi: 'मदद' },
  { key: 'doctor', titleEn: 'Doctor', titleHi: 'डॉक्टर' },
  { key: 'hospital', titleEn: 'Hospital', titleHi: 'अस्पताल' },
  { key: 'police', titleEn: 'Police', titleHi: 'पुलिस' },
  { key: 'letter_a', titleEn: 'Letter A', titleHi: 'अक्षर A' },
  { key: 'letter_b', titleEn: 'Letter B', titleHi: 'अक्षर B' },
  { key: 'letter_c', titleEn: 'Letter C', titleHi: 'अक्षर C' },
  { key: 'number_1', titleEn: 'Number 1', titleHi: 'संख्या 1' },
];

export const REAL_LIFE_SCENARIOS: RealLifeScenario[] = [
  {
    id: 'scenario_doctor',
    titleEn: "At the Doctor's Clinic",
    titleHi: 'डॉक्टर के क्लिनिक में',
    setting: 'Clinic Reception & Consultation',
    steps: [
      {
        id: 's1',
        speaker: 'Receptionist',
        promptEn: 'Greet the receptionist politely.',
        promptHi: 'रिसेप्शन पर विनम्र अभिवादन करें।',
        targetWord: 'Hello / Namaste',
        compareKey: 'hello',
      },
      {
        id: 's2',
        speaker: 'You',
        promptEn: 'Ask to see the Doctor.',
        promptHi: 'डॉक्टर से मिलने का संकेत करें।',
        targetWord: 'Doctor',
        compareKey: 'doctor',
      },
      {
        id: 's3',
        speaker: 'Doctor',
        promptEn: 'Express gratitude after the check-up.',
        promptHi: 'जाँच के बाद धन्यवाद कहें।',
        targetWord: 'Thank You',
        compareKey: 'thank_you',
      },
    ],
  },
  {
    id: 'scenario_shop',
    titleEn: 'At the Neighbourhood Shop',
    titleHi: 'दुकान पर खरीदारी',
    setting: 'Local Grocery / Pharmacy',
    steps: [
      {
        id: 'sh1',
        speaker: 'Shopkeeper',
        promptEn: 'Greet the shopkeeper.',
        promptHi: 'दुकानदार का अभिवादन करें।',
        targetWord: 'Hello / Namaste',
        compareKey: 'hello',
      },
      {
        id: 'sh2',
        speaker: 'You',
        promptEn: 'Ask for Water politely.',
        promptHi: 'विनम्रता से पानी माँगें।',
        targetWord: 'Water',
        compareKey: 'water',
      },
      {
        id: 'sh3',
        speaker: 'Shopkeeper',
        promptEn: 'Say Thank You before leaving.',
        promptHi: 'जाने से पहले धन्यवाद कहें।',
        targetWord: 'Thank You',
        compareKey: 'thank_you',
      },
    ],
  },
];

export function getSignsForLanguage(lang: SignLanguageCode): SignItem[] {
  return ALL_SIGNS.filter((s) => s.language === lang);
}

export function getOrderedLessons(
  lang: SignLanguageCode,
  goal: LearningGoal
): LessonModule[] {
  const base = LESSON_MODULES.filter((l) => l.language === lang);
  const priority = (cat: LessonCategory, order: number): number => {
    if (goal === 'emergency' && cat === 'EMERGENCY') return 0;
    if (goal === 'family' && (cat === 'FAMILY' || cat === 'GREETINGS'))
      return 0;
    if (goal === 'school' && (cat === 'ALPHABET' || cat === 'DAILY_LIFE'))
      return 0;
    return order;
  };
  return [...base].sort(
    (a, b) =>
      priority(a.category, a.order) - priority(b.category, b.order) ||
      a.order - b.order
  );
}

export function getCompareEntries(): CompareEntry[] {
  return COMPARE_KEYS.map(({ key, titleEn, titleHi }) => ({
    compareKey: key,
    titleEn,
    titleHi,
    islSign: ALL_SIGNS.find((s) => s.language === 'ISL' && s.compareKey === key),
    aslSign: ALL_SIGNS.find((s) => s.language === 'ASL' && s.compareKey === key),
    bslSign: ALL_SIGNS.find((s) => s.language === 'BSL' && s.compareKey === key),
  }));
}

export function getSignOfTheDay(lang: SignLanguageCode): SignItem {
  const list = getSignsForLanguage(lang);
  const dayIndex = Math.floor(Date.now() / 86_400_000);
  return list[dayIndex % list.length];
}

export function computeBadges(
  xp: number,
  streakDays: number,
  masteredCount: number,
  emergencyPracticed: boolean
): BadgeItem[] {
  return [
    {
      id: 'b_first_sign',
      title: 'First Bridge',
      description: 'Practised your first sign',
      unlocked: xp >= 10,
    },
    {
      id: 'b_streak_3',
      title: 'Steady Hands',
      description: 'Reached a 3-day streak',
      unlocked: streakDays >= 3,
    },
    {
      id: 'b_master_5',
      title: 'Bridge Builder',
      description: 'Mastered 5 signs',
      unlocked: masteredCount >= 5,
    },
    {
      id: 'b_emergency',
      title: 'Ready to Help',
      description: 'Practised an Emergency Pack sign',
      unlocked: emergencyPracticed,
    },
    {
      id: 'b_xp_250',
      title: 'Sign Explorer',
      description: 'Earned 250 XP',
      unlocked: xp >= 250,
    },
  ];
}
