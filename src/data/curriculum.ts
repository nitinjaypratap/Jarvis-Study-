import type {
  ClassBand,
  MissionDefinition,
  SubjectId,
  SubjectMeta,
} from '../domain/models';

export const SUBJECT_CATALOG: SubjectMeta[] = [
  {
    id: 'mathematics',
    name: 'Mathematics',
    shortLabel: 'Maths',
    orbitColor: '#00E5FF',
    description: 'Algebra, geometry, trigonometry, and quantitative reasoning.',
    planetX: 220,
    planetY: 165,
    radius: 34,
  },
  {
    id: 'physics',
    name: 'Physics',
    shortLabel: 'Physics',
    orbitColor: '#38BDF8',
    description: 'Motion, force, electricity, optics, and physical laws.',
    planetX: 480,
    planetY: 120,
    radius: 30,
  },
  {
    id: 'chemistry',
    name: 'Chemistry',
    shortLabel: 'Chemistry',
    orbitColor: '#BB86FC',
    description: 'Atoms, reactions, bonding, acids-bases, and stoichiometry.',
    planetX: 760,
    planetY: 185,
    radius: 28,
  },
  {
    id: 'biology',
    name: 'Biology',
    shortLabel: 'Biology',
    orbitColor: '#34D399',
    description: 'Cells, life processes, genetics, and human systems.',
    planetX: 710,
    planetY: 385,
    radius: 27,
  },
  {
    id: 'english',
    name: 'English',
    shortLabel: 'English',
    orbitColor: '#A78BFA',
    description: 'Grammar precision, reading inference, and clear writing.',
    planetX: 265,
    planetY: 390,
    radius: 25,
  },
  {
    id: 'social_science',
    name: 'Social Science',
    shortLabel: 'Social',
    orbitColor: '#FBBF24',
    description: 'Indian history, civics, constitution, and geography.',
    planetX: 495,
    planetY: 320,
    radius: 29,
  },
];

export const CURRICULUM_MISSIONS: MissionDefinition[] = [
  // Mathematics
  {
    id: 'math_quad_roots',
    title: 'Nature of Quadratic Roots',
    subject: 'mathematics',
    chapter: 'Quadratic Equations',
    classBands: ['secondary', 'senior'],
    difficulty: 'Core',
    estimatedMinutes: 6,
    xpReward: 70,
    offlineKeyIdea: 'Discriminant D = b² − 4ac determines whether roots are real and distinct (D > 0), equal (D = 0), or non-real (D < 0).',
    question: {
      id: 'q_math_quad',
      prompt: 'For the equation 2x² − 4x + 2 = 0, what is the nature of its roots?',
      options: [
        'Two distinct real roots',
        'Two equal real roots',
        'No real roots',
        'One positive and one irrational root',
      ],
      correctIndex: 1,
      honestCorrection:
        'Check the discriminant: D = b² − 4ac = (−4)² − 4(2)(2) = 16 − 16 = 0. When D equals zero, the parabola just touches the x-axis, producing two equal real roots (x = 1, 1).',
      conceptSummary:
        'Exact calculation: D = 16 − 16 = 0, giving x = −b / 2a = 4 / 4 = 1 (repeated). Always evaluate D before factoring.',
      hint: 'Substitute a = 2, b = −4, c = 2 into b² − 4ac.',
    },
  },
  {
    id: 'math_linear_ratio',
    title: 'Ratio & Unitary Reasoning',
    subject: 'mathematics',
    chapter: 'Comparing Quantities',
    classBands: ['middle'],
    difficulty: 'Core',
    estimatedMinutes: 5,
    xpReward: 60,
    offlineKeyIdea: 'First find the value of 1 unit, then multiply by the target quantity.',
    question: {
      id: 'q_math_unit',
      prompt: 'If 6 notebooks cost ₹270, what will 10 identical notebooks cost?',
      options: ['₹400', '₹420', '₹450', '₹480'],
      correctIndex: 2,
      honestCorrection:
        'Unit cost is ₹270 ÷ 6 = ₹45 per notebook. Multiplying ₹45 × 10 gives ₹450. Avoid adding a flat difference like ₹270 + 4×40.',
      conceptSummary:
        '₹270 ÷ 6 = ₹45 per notebook → ₹45 × 10 = ₹450. Unitary method prevents shortcut arithmetic errors.',
      hint: 'Divide 270 by 6 first to get the cost of one notebook.',
    },
  },
  {
    id: 'math_ap_sum',
    title: 'Arithmetic Progression Sum',
    subject: 'mathematics',
    chapter: 'Sequences & Series',
    classBands: ['secondary', 'senior'],
    difficulty: 'Applied',
    estimatedMinutes: 7,
    xpReward: 85,
    offlineKeyIdea: 'Sₙ = (n / 2) × [2a + (n − 1)d] sums the first n terms of an AP.',
    question: {
      id: 'q_math_ap',
      prompt: 'What is the sum of the first 20 positive odd integers (1, 3, 5, …)?',
      options: ['380', '400', '420', '441'],
      correctIndex: 1,
      honestCorrection:
        'With a = 1, d = 2, n = 20: S₂₀ = (20/2)[2(1) + 19(2)] = 10 × 40 = 400. A reliable identity is that the sum of the first n odd integers equals n².',
      conceptSummary:
        'Verified: 10 × (2 + 38) = 400, matching the pattern sum of first n odd numbers = n² = 20².',
      hint: 'Use Sₙ = n/2 · [2a + (n − 1)d] with a = 1 and d = 2.',
    },
  },

  // Physics
  {
    id: 'phy_ohm_law',
    title: 'Current & Resistance Trade-off',
    subject: 'physics',
    chapter: 'Electricity',
    classBands: ['secondary', 'senior'],
    difficulty: 'Core',
    estimatedMinutes: 5,
    xpReward: 65,
    offlineKeyIdea: 'At constant temperature and potential difference V, current I = V / R.',
    question: {
      id: 'q_phy_ohm',
      prompt: 'A circuit keeps voltage constant at 12 V. If resistance increases from 4 Ω to 8 Ω, what happens to the current?',
      options: [
        'It doubles from 3 A to 6 A',
        'It halves from 3 A to 1.5 A',
        'It drops by 4 A',
        'It stays fixed at 3 A',
      ],
      correctIndex: 1,
      honestCorrection:
        'By Ohm law, I = V / R. Initially I = 12 / 4 = 3 A. After doubling resistance to 8 Ω, I = 12 / 8 = 1.5 A. Current is inversely proportional to resistance, not linear subtraction.',
      conceptSummary:
        'I₁ = 12/4 = 3 A and I₂ = 12/8 = 1.5 A. Doubling resistance always halves current under fixed voltage.',
      hint: 'Compute I = V / R for both 4 Ω and 8 Ω separately.',
    },
  },
  {
    id: 'phy_motion_slope',
    title: 'Speed & Distance-Time Slope',
    subject: 'physics',
    chapter: 'Motion & Time',
    classBands: ['middle', 'secondary'],
    difficulty: 'Core',
    estimatedMinutes: 4,
    xpReward: 55,
    offlineKeyIdea: 'Slope of a distance-time graph equals speed (Δdistance / Δtime).',
    question: {
      id: 'q_phy_slope',
      prompt: 'On a distance-time graph, a horizontal straight line parallel to the time axis means the object is:',
      options: [
        'Moving at constant high speed',
        'Accelerating uniformly',
        'At rest (zero speed)',
        'Moving backward',
      ],
      correctIndex: 2,
      honestCorrection:
        'A horizontal line means distance does not change as time increases (Δd = 0). Therefore speed = 0 / Δt = 0, so the object is at rest.',
      conceptSummary:
        'Zero slope on a distance-time graph always means zero speed (stationary). Constant non-zero speed appears as a slanted straight line.',
      hint: 'Check whether the vertical distance value changes as you move right along time.',
    },
  },
  {
    id: 'phy_newton_third',
    title: 'Action-Reaction Force Pairs',
    subject: 'physics',
    chapter: 'Laws of Motion',
    classBands: ['secondary', 'senior'],
    difficulty: 'Applied',
    estimatedMinutes: 6,
    xpReward: 75,
    offlineKeyIdea: 'Action and reaction forces are equal and opposite, but act on two different bodies.',
    question: {
      id: 'q_phy_newton',
      prompt: 'If action and reaction forces are equal and opposite, why do they NOT cancel each other out?',
      options: [
        'One acts slightly before the other',
        'They act on two different bodies',
        'Friction removes the reaction force',
        'Only heavy objects produce reaction forces',
      ],
      correctIndex: 1,
      honestCorrection:
        'Forces only cancel when applied to the same object. Action-reaction pairs always act on two distinct interacting bodies, simultaneously, with equal magnitude.',
      conceptSummary:
        'Because force A acts on body 2 and force B acts on body 1, each body experiences its own net force independently.',
      hint: 'Ask yourself: do both forces push the same object?',
    },
  },

  // Chemistry
  {
    id: 'chem_ph_scale',
    title: 'pH Scale & Ion Concentration',
    subject: 'chemistry',
    chapter: 'Acids, Bases & Salts',
    classBands: ['middle', 'secondary'],
    difficulty: 'Core',
    estimatedMinutes: 5,
    xpReward: 60,
    offlineKeyIdea: 'pH < 7 is acidic (higher H⁺), pH = 7 is neutral, pH > 7 is basic (higher OH⁻).',
    question: {
      id: 'q_chem_ph',
      prompt: 'Solution A has pH 3 and Solution B has pH 6. Which statement is accurate?',
      options: [
        'Solution B is more acidic than A',
        'Solution A is more acidic than B',
        'Both solutions are neutral',
        'Solution A is a strong base',
      ],
      correctIndex: 1,
      honestCorrection:
        'On the pH scale, lower numbers indicate higher H⁺ ion concentration. Therefore pH 3 is far more acidic than pH 6 (in fact 10³ = 1,000 times more acidic).',
      conceptSummary:
        'Each 1-unit drop in pH increases acidity by a factor of 10. Lower pH = stronger acidity.',
      hint: 'Neutral pure water sits at pH 7; acids move downward toward 0.',
    },
  },
  {
    id: 'chem_mole_concept',
    title: 'Molar Mass Precision',
    subject: 'chemistry',
    chapter: 'Atoms & Molecules',
    classBands: ['secondary', 'senior'],
    difficulty: 'Applied',
    estimatedMinutes: 6,
    xpReward: 80,
    offlineKeyIdea: 'Moles (n) = Given mass (g) ÷ Molar mass (g/mol).',
    question: {
      id: 'q_chem_mole',
      prompt: 'How many moles of water (H₂O) are present in 36 g of pure water? (H = 1, O = 16)',
      options: ['1 mole', '2 moles', '3 moles', '18 moles'],
      correctIndex: 1,
      honestCorrection:
        'First compute molar mass of H₂O: (2 × 1) + 16 = 18 g/mol. Then divide given mass by molar mass: 36 ÷ 18 = 2 moles.',
      conceptSummary:
        'n = m / M = 36 g / 18 g·mol⁻¹ = 2 mol. Always sum every atom subscript before dividing.',
      hint: 'Find the mass of one H₂O molecule first.',
    },
  },

  // Biology
  {
    id: 'bio_mitosis_meiosis',
    title: 'Cell Division & Chromosome Count',
    subject: 'biology',
    chapter: 'Cell Structure & Division',
    classBands: ['middle', 'secondary', 'senior'],
    difficulty: 'Core',
    estimatedMinutes: 5,
    xpReward: 65,
    offlineKeyIdea: 'Mitosis keeps chromosome count identical (growth/repair); meiosis halves it (gametes).',
    question: {
      id: 'q_bio_div',
      prompt: 'Which type of cell division produces four haploid gametes for sexual reproduction?',
      options: ['Mitosis', 'Binary fission', 'Meiosis', 'Budding'],
      correctIndex: 2,
      honestCorrection:
        'Mitosis produces two genetically identical diploid daughter cells for growth and tissue repair. Meiosis undergoes two divisions to create four haploid (half chromosome count) gametes.',
      conceptSummary:
        'Meiosis halves chromosome number (2n → n) so fertilization restores the full diploid count in the next generation.',
      hint: 'Gametes must carry half the normal chromosome count.',
    },
  },
  {
    id: 'bio_xylem_phloem',
    title: 'Plant Transport Pathways',
    subject: 'biology',
    chapter: 'Life Processes',
    classBands: ['middle', 'secondary'],
    difficulty: 'Core',
    estimatedMinutes: 5,
    xpReward: 60,
    offlineKeyIdea: 'Xylem carries water/minerals upward; phloem translocates prepared food bidirectionally.',
    question: {
      id: 'q_bio_plant',
      prompt: 'Which plant tissue transports sucrose (food) from leaves to growing roots and fruits?',
      options: ['Xylem vessels', 'Phloem sieve tubes', 'Epidermis', 'Stomata'],
      correctIndex: 1,
      honestCorrection:
        'Xylem moves water and dissolved minerals upward from roots. Phloem handles translocation of prepared food (sucrose) in both upward and downward directions using energy (ATP).',
      conceptSummary:
        'Remember: Xylem = Water (one-way up), Phloem = Food (two-way translocation).',
      hint: 'Stomata exchange gases; compare xylem and phloem roles.',
    },
  },

  // English
  {
    id: 'eng_active_passive',
    title: 'Active & Passive Precision',
    subject: 'english',
    chapter: 'Grammar & Voice',
    classBands: ['middle', 'secondary', 'senior'],
    difficulty: 'Core',
    estimatedMinutes: 4,
    xpReward: 50,
    offlineKeyIdea: 'Match the passive auxiliary tense strictly to the original active verb tense.',
    question: {
      id: 'q_eng_voice',
      prompt: 'Choose the grammatically accurate passive form of: "The committee approved the revised syllabus."',
      options: [
        'The revised syllabus is approved by the committee.',
        'The revised syllabus was approved by the committee.',
        'The revised syllabus has approved by the committee.',
        'The revised syllabus had been approved by the committee.',
      ],
      correctIndex: 1,
      honestCorrection:
        '"Approved" is simple past tense. Converting to passive requires "was/were + past participle" — "was approved". Changing to "is" shifts the tense to present, and "has approved" drops the passive "been".',
      conceptSummary:
        'Simple past active (V₂) → Simple past passive (was/were + V₃). Keep tense unchanged when transforming voice.',
      hint: 'Identify the tense of the verb "approved" first.',
    },
  },

  // Social Science
  {
    id: 'soc_constitution_art',
    title: 'Fundamental Rights Foundations',
    subject: 'social_science',
    chapter: 'Indian Constitution',
    classBands: ['middle', 'secondary', 'senior'],
    difficulty: 'Core',
    estimatedMinutes: 5,
    xpReward: 60,
    offlineKeyIdea: 'Part III of the Indian Constitution guarantees six enforceable Fundamental Rights.',
    question: {
      id: 'q_soc_const',
      prompt: 'Which feature allows citizens to approach the Supreme Court directly if a Fundamental Right is violated?',
      options: [
        'Directive Principles of State Policy',
        'Right to Constitutional Remedies',
        'Fundamental Duties',
        'Preamble Clause',
      ],
      correctIndex: 1,
      honestCorrection:
        'Directive Principles guide government policy and are non-justiciable. Article 32 (Right to Constitutional Remedies) empowers citizens to move the Supreme Court via writs to protect Fundamental Rights.',
      conceptSummary:
        'Right to Constitutional Remedies (Article 32) makes the other Fundamental Rights enforceable in practice.',
      hint: 'Dr. B.R. Ambedkar called this right the heart and soul of the Constitution.',
    },
  },
];

export interface OfflineReferenceCard {
  id: string;
  subject: SubjectId;
  title: string;
  formula: string;
  note: string;
}

export const OFFLINE_REFERENCE_CARDS: OfflineReferenceCard[] = [
  {
    id: 'ref_quad',
    subject: 'mathematics',
    title: 'Quadratic Formula',
    formula: 'x = (−b ± √(b² − 4ac)) / 2a',
    note: 'Check discriminant D = b² − 4ac first to classify root nature.',
  },
  {
    id: 'ref_ohm',
    subject: 'physics',
    title: 'Ohm Law & Power',
    formula: 'V = I × R   |   P = V × I = I²R',
    note: 'Valid for ohmic conductors at constant temperature.',
  },
  {
    id: 'ref_mole',
    subject: 'chemistry',
    title: 'Mole Relation',
    formula: 'n = Given Mass / Molar Mass',
    note: '1 mole always contains 6.022 × 10²³ particles.',
  },
  {
    id: 'ref_bio',
    subject: 'biology',
    title: 'Photosynthesis Summary',
    formula: '6CO₂ + 6H₂O → C₆H₁₂O₆ + 6O₂',
    note: 'Occurs in chloroplasts in the presence of sunlight and chlorophyll.',
  },
  {
    id: 'ref_eng',
    subject: 'english',
    title: 'Subject-Verb Check',
    formula: 'Singular subject → Singular verb',
    note: 'Words like "each", "everyone", and "neither" take singular verbs.',
  },
  {
    id: 'ref_soc',
    subject: 'social_science',
    title: 'Constitutional Structure',
    formula: 'Legislature · Executive · Judiciary',
    note: 'Separation of powers prevents any single branch from dominating.',
  },
];

export function getMissionsForClass(studentClass: number): MissionDefinition[] {
  let band: ClassBand = 'secondary';
  if (studentClass <= 8) band = 'middle';
  else if (studentClass >= 11) band = 'senior';

  const primary = CURRICULUM_MISSIONS.filter((m) => m.classBands.includes(band));
  const secondary = CURRICULUM_MISSIONS.filter((m) => !m.classBands.includes(band));
  return [...primary, ...secondary];
}

export function getSubjectMeta(id: SubjectId): SubjectMeta {
  return SUBJECT_CATALOG.find((s) => s.id === id) ?? SUBJECT_CATALOG[0];
}
