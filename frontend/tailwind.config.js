/** @type {import('tailwindcss').Config} */
export default {
  darkMode: 'class',
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        ink: '#173042',
        mist: '#f4efe4',
        coral: '#f28f6b',
        teal: '#1f7a8c',
        pine: '#0f3d3e',
        night: '#0d1b2a',
      },
      fontFamily: {
        sans: ['Manrope', 'Segoe UI', 'sans-serif'],
        display: ['Space Grotesk', 'Segoe UI', 'sans-serif'],
      },
      boxShadow: {
        soft: '0 24px 50px -24px rgba(15, 61, 62, 0.32)',
      },
      backgroundImage: {
        'hero-grid':
          'radial-gradient(circle at top right, rgba(242,143,107,0.2), transparent 28%), radial-gradient(circle at bottom left, rgba(31,122,140,0.18), transparent 26%)',
      },
    },
  },
  plugins: [],
}
