/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        sport: {
          primary: '#0F766E',
          secondary: '#F97316',
          dark: '#0B1220',
          gold: '#F5B301',
          silver: '#B0B7C3',
          bronze: '#CD7F32'
        }
      },
      keyframes: {
        'pop-in': {
          '0%': { transform: 'scale(0.85)', opacity: '0' },
          '100%': { transform: 'scale(1)', opacity: '1' }
        },
        'progress-fill': {
          '0%': { width: '0%' },
          '100%': { width: 'var(--progress-width)' }
        }
      },
      animation: {
        'pop-in': 'pop-in 0.3s ease-out',
        'progress-fill': 'progress-fill 1s ease-out forwards'
      }
    },
  },
  plugins: [],
}
