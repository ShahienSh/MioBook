// /** @type {import('tailwindcss').Config} */
// module.exports = {
//     content: [
//       "./index.html",
//       "./src/**/*.{js,ts,jsx,tsx}",
//       // Add any other file paths that contain Tailwind classes
//     ],
//     theme: {
//       extend: {
//         colors: {
//           primary: '#3B82F6', // blue-500
//           secondary: '#10B981', // emerald-500
//           danger: '#EF4444', // red-500
//         },
//         fontFamily: {
//           sans: ['Inter', 'sans-serif'],
//         },
//         spacing: {
//           128: '32rem',
//         }
//       },
//     },
//     plugins: [
//       require('@tailwindcss/forms'), // Optional plugin for better form styles
//       require('@tailwindcss/typography'), // Optional plugin for prose styling
//     ],
//   }

module.exports = {
    content: [
      "./index.html",
      "./src/**/*.{js,ts,jsx,tsx}",
    ],
    theme: {
      extend: {},
    },
    plugins: [],
  }