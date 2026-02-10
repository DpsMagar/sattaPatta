/* eslint-disable @typescript-eslint/no-require-imports */
const postcss = require('postcss');
const tailwindcss = require('tailwindcss');
const autoprefixer = require('autoprefixer');
const fs = require('fs');
const path = require('path');

const input = fs.readFileSync('./src/app/globals.css', 'utf8');

postcss([tailwindcss, autoprefixer])
  .process(input, { from: './src/app/globals.css', to: '../Backend/src/main/resources/static/css/app.css' })
  .then(result => {
    const outputDir = path.dirname('../Backend/src/main/resources/static/css/app.css');
    if (!fs.existsSync(outputDir)) {
      fs.mkdirSync(outputDir, { recursive: true });
    }
    fs.writeFileSync('../Backend/src/main/resources/static/css/app.css', result.css);
    console.log('CSS built successfully!');
  })
  .catch(err => {
    console.error('Error building CSS:', err);
    process.exit(1);
  });
