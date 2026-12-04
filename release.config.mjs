const isDryRun = process.env.SEMANTIC_RELEASE_DRY_RUN === 'true';

const plugins = [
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
];

if (!isDryRun) {
  plugins.push([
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
  ]);
}

export default {
  branches: ['main'],
  plugins,
};
