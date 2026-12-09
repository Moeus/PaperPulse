/** @type {import('tailwindcss').Config} */
export default {
  darkMode: 'class',
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: { ink: '#152527', teal: '#007f73', paper: '#f6f8f7' },
      fontFamily: { sans: ['Inter', 'Noto Sans SC', 'sans-serif'] },
    },
  },
  plugins: [],
}
