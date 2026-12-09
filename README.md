# Link Click

Drop anything in and it comes back a link. A responsive link and file catalog built with Next.js, Convex

## Features

- 🔐 **Clerk Authentication** - Sign in with Clerk; Convex verifies Clerk-issued JWTs
- 📁 **Folder Organization** - Create folders to organize your links
- 🔗 **Link Management** - Add links with titles, URLs, and keywords; each shows its site's favicon
- 📎 **File Uploads** - Upload any file (images, PDFs, Word documents, ...) through UploadThing and keep it as a copyable link, shown with a file-type icon
- 🔍 **Global Search** - Search across all links by title, URL, or keywords with live updates
- 📋 **Copy URLs** - Easy one-click URL copying
- 🏷️ **Keywords** - Tag your links for better organization

## Tech Stack

- **Framework**: Next.js 16 with App Router
- **Database**: Convex (serverless database)
- **Auth**: Clerk (`convex` JWT template, verified by `convex/auth.config.ts`)
- **Styling**: Tailwind CSS
- **Icons**: Lucide React
- **Design**: the Catalog design language: drawers, index cards and tear-off copy tickets, with four themes (Stacks, Night Shift, Blueprint, Manila)
- **Fonts**: Bricolage Grotesque, JetBrains Mono
- **TypeScript**: Full type safety

## Getting Started

### Prerequisites

- Node.js 18+ and pnpm
- A Convex account (free at [convex.dev](https://convex.dev))

### Installation

1. **Clone and install dependencies**:
   ```bash
   pnpm install
   ```

2. **Set up Convex**:
   ```bash
   npx convex dev
   ```
   This will:
   - Create a new Convex project (if needed)
   - Generate a `.env.local` file with your Convex URL
   - Start the Convex development server

3. **Start the development server**:
   ```bash
   pnpm dev
   ```

4. **Open your browser** and navigate to `http://localhost:3000`

### Environment Variables

`.env.local` for the website:

```env
NEXT_PUBLIC_CONVEX_URL=your_convex_deployment_url
NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY=pk_...
CLERK_SECRET_KEY=sk_...
UPLOADTHING_TOKEN=...
```

Pull the Clerk keys with `npx clerk env pull` (the project is linked with `npx clerk link`).

On the Convex deployment, set the Clerk issuer (the Frontend API URL) so Convex can verify Clerk's JWTs:

```bash
npx convex env set CLERK_JWT_ISSUER_DOMAIN https://<your-app>.clerk.accounts.dev
```

The Clerk instance needs a JWT template named `convex` with `"aud": "convex"`.

File uploads use [UploadThing](https://uploadthing.com). Copy the app's token from the UploadThing
dashboard (API Keys) into `.env.local` as `UPLOADTHING_TOKEN` (and into the Vercel project). Set the
same token on the Convex deployment so deleting a file item also deletes the stored file:

```bash
npx convex env set UPLOADTHING_TOKEN <token>
```

## Usage

### Getting Started
1. **Sign Up**: Create an account through Clerk
2. **Create Folders**: Organize your links into folders
3. **Add Links**: Add links with titles, URLs, and optional keywords
4. **Search**: Use the global search to find links across all folders
5. **Copy & Share**: Easily copy URLs for sharing

### Features

- **Folder Management**: Click on folders to view their contents
- **Live Search**: Search updates as you type
- **Mobile Optimized**: Responsive design that works great on mobile
- **Visual Feedback**: Beautiful hover effects and animations

## Design

The application features a **liquid glass** design inspired by Apple's iOS 26 design language:

- **Glass Effects**: Translucent surfaces with backdrop blur
- **Warm Color Palette**: Cream and brown tones for a sophisticated look
- **Typography**: Libre Baskerville for headings, clean and readable
- **Mobile-First**: Responsive design optimized for mobile usage
- **Smooth Animations**: Subtle transitions and hover effects

## Database Schema

Users live in Clerk. Convex has two tables, each owned by the Clerk user's `tokenIdentifier`:

- **Folders**: Name, owner, timestamps
- **Links**: Title, URL, keywords, folder, owner

## Development

### Project Structure

```
src/
├── app/                 # Next.js app router
├── components/
│   ├── dashboard/      # Main app components
│   ├── providers/      # Clerk + Convex providers
│   └── ui/            # Reusable UI components
├── lib/               # Utilities
├── proxy.ts           # Clerk middleware
convex/               # Database schema and functions
```

### Contributing
Feel free to fork and modify for your own use!

## License

MIT License - feel free to use this code for your own projects!
