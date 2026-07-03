import pluginVue from 'eslint-plugin-vue'
import tsPlugin from '@typescript-eslint/eslint-plugin'
import tsParser from '@typescript-eslint/parser'
import prettierPlugin from 'eslint-plugin-prettier'
import prettierConfig from 'eslint-config-prettier'

const sharedRules = {
  ...tsPlugin.configs['recommended'].rules,
  ...prettierConfig.rules,
  'prettier/prettier': 'error',
  'no-console': process.env.NODE_ENV === 'production' ? 'warn' : 'off',
  'no-debugger': process.env.NODE_ENV === 'production' ? 'warn' : 'off',
  '@typescript-eslint/no-explicit-any': 'off',
  'vue/multi-word-component-names': 'off',
}

const sharedGlobals = {
  window: 'readonly',
  document: 'readonly',
  navigator: 'readonly',
  console: 'readonly',
  process: 'readonly',
  localStorage: 'readonly',
  sessionStorage: 'readonly',
  setTimeout: 'readonly',
  clearTimeout: 'readonly',
  atob: 'readonly',
  decodeURIComponent: 'readonly',
  Event: 'readonly',
  alert: 'readonly',
  confirm: 'readonly',
  location: 'readonly',
}

export default [
  { ignores: ['dist/**', 'node_modules/**', 'public/**'] },

  // Vue files — vue-eslint-parser as outer parser, tsParser as inner
  ...pluginVue.configs['flat/recommended'],
  {
    files: ['**/*.vue'],
    plugins: {
      '@typescript-eslint': tsPlugin,
      prettier: prettierPlugin,
    },
    languageOptions: {
      parserOptions: {
        parser: tsParser,
        ecmaVersion: 2021,
        sourceType: 'module',
      },
      globals: sharedGlobals,
    },
    rules: sharedRules,
  },

  // TS/TSX files — tsParser directly
  {
    files: ['**/*.ts', '**/*.tsx'],
    plugins: {
      '@typescript-eslint': tsPlugin,
      prettier: prettierPlugin,
    },
    languageOptions: {
      parser: tsParser,
      parserOptions: {
        ecmaVersion: 2021,
        sourceType: 'module',
      },
      globals: sharedGlobals,
    },
    rules: sharedRules,
  },
]
