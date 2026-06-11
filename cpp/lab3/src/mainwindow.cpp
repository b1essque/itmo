#include "mainwindow.h"

MainWindow::MainWindow(QWidget *parent, const QString &initialPath) : QMainWindow(parent)
{
	setMinimumSize(800, 600);
	resize(1000, 500);

	QWidget *mainWidget = new QWidget;
	QVBoxLayout *mainLayout = new QVBoxLayout(mainWidget);

	LeftWindow *left = new LeftWindow();
	RightWindow *right = new RightWindow();

	QToolBar *toolBar = new QToolBar(this);
	addToolBar(Qt::BottomToolBarArea, toolBar);
	connect(left, &LeftWindow::fatFileSelected, right, &RightWindow::openFatFromPath);

	QSplitter *splitter = new QSplitter(this);
	splitter->addWidget(left);
	splitter->addWidget(right);
	splitter->setSizes({ width() / 2, width() / 2 });

	mainLayout->addWidget(splitter);
	setCentralWidget(mainWidget);

	if (!initialPath.isEmpty())
	{
		QFileInfo fileInfo(initialPath);
		if (fileInfo.exists() && fileInfo.isFile())
			right->openFatFromPath(initialPath);
		else
			QMessageBox::warning(this, "Ошибка", "Указанный файл не существует:\n" + initialPath);
	}

	QAction *actionF1 = new QAction("[F1] About", this);
	actionF1->setShortcut(QKeySequence("F1"));
	toolBar->addAction(actionF1);

	connect(
		actionF1,
		&QAction::triggered,
		this,
		[this]
		{
			QMessageBox::about(
				this,
				"О программе",
				"Создатель: Гомонюк Артём Владимирович.\n"
				"Группа: M3133.\n"
				"Версия: 1.0.0.\n"
				"О проекте: Двухпанельный файловый менеджер, позволяющий просматривать структуру FAT носителей.\n");
		});

	QAction *actionF2 = new QAction("[F2] Mount", this);
	actionF2->setShortcut(QKeySequence("F2"));
	toolBar->addAction(actionF2);

	connect(actionF2, &QAction::triggered, left, &LeftWindow::processMount);

	QAction *actionF3 = new QAction("[F3] Size", this);
	actionF3->setShortcut(QKeySequence("F3"));
	toolBar->addAction(actionF3);

	connect(actionF3, &QAction::triggered, left, &LeftWindow::calculateDirectorySizes);

	QAction *actionF4 = new QAction("[F4] Mount...", this);
	actionF4->setShortcut(QKeySequence("F4"));
	toolBar->addAction(actionF4);

	connect(
		actionF4,
		&QAction::triggered,
		this,
		[this, left]()
		{
			QString filePath = QInputDialog::getText(this, "Mount", "Введите путь к файлу:");

			if (filePath.isEmpty())
				return;

			left->processImageMount(filePath);
		});

	QAction *actionF5 = new QAction("[F5] Copy", this);
	actionF5->setShortcut(QKeySequence("F5"));
	toolBar->addAction(actionF5);

	connect(
		actionF5,
		&QAction::triggered,
		this,
		[this, left, right]
		{
			QModelIndexList index = right->getSelectedIndexes();

			if (index.isEmpty())
			{
				QModelIndex current = right->getCurrentIndex();
				if (current.isValid())
					index.append(current);
			}

			if (index.isEmpty())
			{
				QMessageBox::warning(this, "Ошибка", "Нет файлов для копирования");
				return;
			}

			QString destDir = left->getCurrentPath();
			right->copyFiles(index, destDir);
		});

	QAction *actionF7 = new QAction("[F7] Mkdir", this);
	actionF7->setShortcut(QKeySequence("F7"));
	toolBar->addAction(actionF7);

	connect(actionF7, &QAction::triggered, left, &LeftWindow::createDirectory);

	QAction *actionF8 = new QAction("[F8] Delete", this);
	actionF8->setShortcut(QKeySequence("F8"));
	toolBar->addAction(actionF8);

	connect(actionF8, &QAction::triggered, left, &LeftWindow::deleteSelectedItems);

	QAction *actionF9 = new QAction("[F9] Change Theme");
	actionF9->setShortcut(QKeySequence("F9"));
	toolBar->addAction(actionF9);

	connect(actionF9, &QAction::triggered, this, &MainWindow::changeTheme);

	QAction *actionF10 = new QAction("[F10] Exit");
	actionF10->setShortcut(QKeySequence("F10"));
	toolBar->addAction(actionF10);

	connect(
		actionF10,
		&QAction::triggered,
		this,
		[this]()
		{
			auto reply = QMessageBox::question(this, "Выход", "Вы действительно хотите выйти?", QMessageBox::Yes | QMessageBox::No);
			if (reply == QMessageBox::Yes)
				close();
		});
}

void MainWindow::changeTheme()
{
	isDarkTheme = !isDarkTheme;
	applyDarkTheme(isDarkTheme);
}

void MainWindow::applyDarkTheme(bool enable)
{
	if (enable)
	{
		qApp->setStyleSheet(R"(
            QWidget {
                background: #333333;
                color: #FFFFFF;
            }
            QPushButton {
                background: #555555;
            }
            QPushButton:hover {
                background: #666666;
            }
            QTreeView, QListView {
                background: #222222;
                color: #FFFFFF;
                alternate-background-color: #2A2A2A;
            }
            QHeaderView::section {
                background: #444444;
                color: #FFFFFF;
            }
            QSplitter::handle {
                background: #444444;
            }
        )");
	}
	else
		qApp->setStyleSheet("");
}

MainWindow::~MainWindow() {}
