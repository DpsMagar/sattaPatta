import type { Config } from 'tailwindcss';

const config: Config = {
  content: [
    './src/pages/**/*.{js,ts,jsx,tsx,mdx}',
    './src/components/**/*.{js,ts,jsx,tsx,mdx}',
    './src/app/**/*.{js,ts,jsx,tsx,mdx}',
    '../Backend/src/main/resources/templates/**/*.html',
  ],
  theme: {
    extend: {},
  },
  plugins: [],
};

export default config;
