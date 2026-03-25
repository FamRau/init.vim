"------------------------------------------------------------------------------
" init.vim for Neovim
"------------------------------------------------------------------------------

"------------------------------------------------------------------------------
" Plugins
"     using vim-Plug https://github.com/junegunn/vim-plug
"------------------------------------------------------------------------------

call plug#begin(stdpath('data') . '/plugged')

" asynchronous completion framework
Plug 'Shougo/deoplete.nvim', { 'do': ':UpdateRemotePlugins' }

" Nerdtree
Plug 'scrooloose/nerdtree'

" taglist
Plug 'vim-scripts/taglist.vim'

" Vim-Signature to show mark
Plug 'kshenoy/vim-signature'

" Tasklist to show all
Plug 'vim-scripts/TaskList.vim'

" Auto Pairs
Plug 'jiangmiao/auto-pairs'

" code auto-format plugin neoformat
Plug 'sbdchd/neoformat'

" Line Indent
Plug 'Yggdroot/indentLine'

" Ale Code Linting
Plug 'dense-analysis/ale'

" ctrlp Search tool
Plug 'ctrlpvim/ctrlp.vim'

" Highlight yank area
Plug 'machakann/vim-highlightedyank'

" One Theme and vim-Airline
Plug 'rakr/vim-one'
Plug 'sonph/onehalf'
Plug 'vim-airline/vim-airline'
Plug 'altercation/vim-colors-solarized'

" Markdown
Plug 'plasticboy/vim-markdown'

" Markdown Preview
Plug 'skanehira/preview-markdown.vim'

" vim-pandoc
Plug 'vim-pandoc/vim-pandoc'
Plug 'vim-pandoc/vim-pandoc-syntax'

" Dim paragraphs above and below the active paragraph.
Plug 'junegunn/limelight.vim'

" vim-pencil
Plug 'reedes/vim-pencil'

" Goyo
Plug 'junegunn/goyo.vim'

" Language Tool
Plug 'dpelle/vim-LanguageTool'

" quick-scope highlight unique char using f, F
Plug 'unblevable/quick-scope'

" Automatically clear search highlights after you move your cursor.
Plug 'haya14busa/is.vim'

" csv
Plug 'chrisbra/csv.vim'

call plug#end()


"------------------------------------------------------------------------------
" Basic Settings
"    Research any of these by running :help <setting>
"------------------------------------------------------------------------------

syntax enable
filetype plugin indent on
set autoindent
set tabstop=8 softtabstop=0 expandtab shiftwidth=4 smarttab
set hidden
set encoding=utf-8
set hlsearch
set history=1000
set number
set relativenumber
set scrolloff=7
set wildmenu
set foldcolumn=1
set clipboard=unnamed
set nospell
set breakindent
set formatoptions=1
set lbr
set undofile
set undodir=$HOME/.vim/vimundo
set undolevels=1000
let mapleader=","
set termguicolors
set splitright
set splitbelow
set inccommand=nosplit
set incsearch


"------------------------------------------------------------------------------
" Color Settings
"------------------------------------------------------------------------------

" background must be set before colorscheme
set background=dark
colorscheme one

" airline theme
let g:airline_theme='one'


"------------------------------------------------------------------------------
" Basic Mappings
"------------------------------------------------------------------------------

" remove search highlight with enter
nnoremap <CR> :noh<CR><CR>

" Split navigations
nnoremap <C-J> <C-W><C-J>
nnoremap <C-K> <C-W><C-K>
nnoremap <C-L> <C-W><C-L>
nnoremap <C-H> <C-W><C-H>

" Terminal
" Maps ESC to exit terminal's insert mode
if has('nvim')
    tnoremap <silent> <Esc> <C-\><C-n>
endif

" Maps ctrl-c + h to open a new horizontal split with a terminal
nnoremap <C-c>h :sp +terminal<CR>

" Maps ctrl-c + v to open a new vertical split with a terminal
nnoremap <C-c>v :vsp +terminal<CR>

augroup neovim_terminal
    autocmd!

    " Enter Terminal-mode (insert) automatically
    autocmd TermOpen * startinsert

    " Disables number lines on terminal buffers
    autocmd TermOpen * :set nonumber norelativenumber
augroup END


"------------------------------------------------------------------------------
" Specific Plugin Settings
"------------------------------------------------------------------------------

" Autocomplete deoplete
let g:deoplete#enable_at_startup = 1
autocmd InsertLeave,CompleteDone * if pumvisible() == 0 | pclose | endif
inoremap <expr><tab> pumvisible() ? "\<c-n>" : "\<tab>"

" Ale
let g:ale_echo_msg_format = '%code: %%s'
let g:ale_fixers = {'ruby': ['rubocop'], 'javascript': ['prettier']}
let g:ale_linters = {'ruby': ['rubocop'], 'javascript': ['prettier']}
let g:ale_loclist_msg_format = '%code: %%s'
let g:ale_sign_error = 'xx'
let g:ale_sign_info = '!!'
let g:ale_sign_style_error = 'xx'
let g:ale_sign_style_warning = '!!'
let g:ale_sign_warning = '!!'
let g:ale_virtualtext_cursor = 0

" Nerdtree
let NERDTreeIgnore=['\.pyc$', '\~$'] "ignore files in NERDTree
nnoremap <C-d> :NERDTreeToggle<CR>
let g:nerdtree_tabs_open_on_gui_startup=0
let NERDTreeShowBookmarks=1

" taglist
nnoremap <silent> <C-t> :TlistToggle<CR>
let Tlist_Show_One_File = 1
let Tlist_WinWidth = 40

" Tasklist
let g:tlWindowPosition = 1

" neoformat
let g:neoformat_basic_format_align = 1
let g:neoformat_basic_format_retab = 1
let g:neoformat_basic_format_trim = 1
let g:neomake_python_enabled_makers = ['pylint']

" vim markdown
let g:vim_markdown_toc_autofit = 1
set nofoldenable
let g:vim_markdown_folding_style_pythonic = 1
let g:vim_markdown_frontmatter = 1
let g:vim_markdown_strikethrough = 1
let g:preview_markdown_vertical = 1

" Vim-pencil
let g:pencil#wrapModeDefault = 'soft'
let g:pencil#joinspaces = 0

augroup pencil
  autocmd!
  autocmd FileType markdown,mkd call pencil#init()
  autocmd FileType text         call pencil#init({'wrap': 'hard'})
augroup END

" Goyo
function! s:goyo_enter()
  silent !tmux set status off
  silent !tmux list-panes -F '\#F' | grep -q Z || tmux resize-pane -Z
  set noshowmode
  set number
  set relativenumber
  set spelllang=de_AT
  Limelight
endfunction

function! s:goyo_leave()
  silent !tmux set status on
  silent !tmux list-panes -F '\#F' | grep -q Z && tmux resize-pane -Z
  set showmode
  set showcmd
  set spelllang=en_us
  set so=0
  Limelight!
endfunction

autocmd! User GoyoEnter nested call <SID>goyo_enter()
autocmd! User GoyoLeave nested call <SID>goyo_leave()
let g:goyo_width=85

" Language Tool
let g:languagetool_jar='$HOME/Applications/LanguageTool-4.9.1/languagetool-commandline.jar'
let g:languagetool_lang='de-AT'
