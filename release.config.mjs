export default {
  branches: ['main'],
  plugins: [
    [
      '@semantic-release/commit-analyzer',
      {
        preset: 'conventionalcommits',
        parserOpts: {
          mergePattern: null,
        },
      },
    ],
    [
      '@semantic-release/release-notes-generator',
      {
        preset: 'conventionalcommits',
        parserOpts: {
          mergePattern: null,
        },
      },
    ],
    [
      '@semantic-release/github',
      {
        assets: [
          {
            path: 'logger/build/outputs/aar/logger-release.aar',
            name: 'apcoding-logger-${nextRelease.version}.aar',
            label: 'apcoding-logger-${nextRelease.version}.aar',
          },
        ],
      },
    ],
  ],
};
